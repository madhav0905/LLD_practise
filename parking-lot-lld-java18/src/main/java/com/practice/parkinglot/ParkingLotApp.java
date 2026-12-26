package com.practice.parkinglot;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingLotApp {
    public enum VehicleType { BIKE, CAR, TRUCK }
    public enum SpotType { BIKE, CAR, TRUCK }
    public enum GateType { ENTRY, EXIT }
    public enum PricingType { HOURLY, WEEKLY }
    public enum TicketStatus { ACTIVE, COMPLETED }

    public record Vehicle(String registrationNumber, String color, VehicleType type) {
        public Vehicle {
            if (registrationNumber == null || registrationNumber.isBlank()) throw new IllegalArgumentException("Registration number required");
            Objects.requireNonNull(color); Objects.requireNonNull(type);
        }
    }

    public static final class ParkingSpot {
        private final String id; private final SpotType type; private final int x, y;
        private Vehicle vehicle;
        public ParkingSpot(String id, SpotType type, int x, int y) { this.id=id; this.type=type; this.x=x; this.y=y; }
        public String getId(){return id;} public SpotType getType(){return type;} public int getX(){return x;} public int getY(){return y;}
        public synchronized boolean isAvailable(){return vehicle == null;}
        public synchronized Vehicle getVehicle(){return vehicle;}
        // ParkingService must hold this spot's lock when mutating occupancy.
        public void park(Vehicle v){if(vehicle!=null) throw new IllegalStateException("Spot occupied"); vehicle=v;}
        public void release(){if(vehicle==null) throw new IllegalStateException("Spot already empty"); vehicle=null;}
    }

    public record ParkingFloor(String id, int floorNumber, List<ParkingSpot> spots) {
        public ParkingFloor { spots=List.copyOf(spots); }
        public List<ParkingSpot> availableSpots(){return spots.stream().filter(ParkingSpot::isAvailable).toList();}
    }
    public record ParkingGate(String id, GateType type, int x, int y) {}
    public record ParkingLot(String id, String name, List<ParkingFloor> floors, List<ParkingGate> gates) {
        public ParkingLot { floors=List.copyOf(floors); gates=List.copyOf(gates); }
    }

    public static final class Ticket {
        private final String id; private final Vehicle vehicle; private final ParkingSpot spot; private final ParkingGate entryGate;
        private final LocalDateTime entryTime; private final PricingType pricingType; private TicketStatus status=TicketStatus.ACTIVE;
        public Ticket(String id, Vehicle vehicle, ParkingSpot spot, ParkingGate gate, LocalDateTime entry, PricingType pricingType){
            this.id=id; this.vehicle=vehicle; this.spot=spot; this.entryGate=gate; this.entryTime=entry; this.pricingType=pricingType;
        }
        public String getId(){return id;} public Vehicle getVehicle(){return vehicle;} public ParkingSpot getSpot(){return spot;}
        public LocalDateTime getEntryTime(){return entryTime;} public PricingType getPricingType(){return pricingType;}
        public synchronized TicketStatus getStatus(){return status;} public synchronized void complete(){if(status!=TicketStatus.ACTIVE) throw new IllegalStateException("Ticket not active"); status=TicketStatus.COMPLETED;}
    }

    public interface SpotAllocationStrategy { List<ParkingSpot> findCandidates(Vehicle vehicle, List<ParkingSpot> spots, ParkingGate gate); }
    public static final class NearestSpotAllocationStrategy implements SpotAllocationStrategy {
        public List<ParkingSpot> findCandidates(Vehicle vehicle,List<ParkingSpot> spots,ParkingGate gate){
            return spots.stream().filter(s->compatible(vehicle.type(),s.type)).filter(ParkingSpot::isAvailable)
                .sorted(Comparator.comparingInt((ParkingSpot s)->Math.abs(s.x-gate.x)+Math.abs(s.y-gate.y)).thenComparing(ParkingSpot::getId)).toList();
        }
        private boolean compatible(VehicleType v,SpotType s){return switch(v){case BIKE->true;case CAR->s==SpotType.CAR||s==SpotType.TRUCK;case TRUCK->s==SpotType.TRUCK;};}
    }

    public interface PricingStrategy { BigDecimal calculateFee(Vehicle vehicle, LocalDateTime entry, LocalDateTime exit); }
    public static final class HourlyPricingStrategy implements PricingStrategy {
        private final Map<VehicleType,BigDecimal> rates;
        public HourlyPricingStrategy(Map<VehicleType,BigDecimal> rates){this.rates=Map.copyOf(rates);}
        public BigDecimal calculateFee(Vehicle v,LocalDateTime in,LocalDateTime out){validate(in,out);long mins=Math.max(0,Duration.between(in,out).toMinutes());long units=Math.max(1,(mins+59)/60);return rate(v).multiply(BigDecimal.valueOf(units));}
        private BigDecimal rate(Vehicle v){BigDecimal r=rates.get(v.type());if(r==null)throw new IllegalArgumentException("Missing rate");return r;}
        static void validate(LocalDateTime in,LocalDateTime out){if(out.isBefore(in))throw new IllegalArgumentException("Exit before entry");}
    }
    public static final class WeeklyPricingStrategy implements PricingStrategy {
        private final Map<VehicleType,BigDecimal> rates;
        public WeeklyPricingStrategy(Map<VehicleType,BigDecimal> rates){this.rates=Map.copyOf(rates);}
        public BigDecimal calculateFee(Vehicle v,LocalDateTime in,LocalDateTime out){HourlyPricingStrategy.validate(in,out);long mins=Math.max(0,Duration.between(in,out).toMinutes());long week=7L*24*60;long units=Math.max(1,(mins+week-1)/week);BigDecimal r=rates.get(v.type());if(r==null)throw new IllegalArgumentException("Missing rate");return r.multiply(BigDecimal.valueOf(units));}
    }
    public static final class PricingStrategyProvider {
        private final Map<PricingType,PricingStrategy> strategies;
        public PricingStrategyProvider(Map<PricingType,PricingStrategy> strategies){this.strategies=Map.copyOf(strategies);}
        public PricingStrategy get(PricingType type){PricingStrategy s=strategies.get(type);if(s==null)throw new IllegalArgumentException("Unsupported pricing type");return s;}
    }

    public static final class SpotLockManager {
        private final ConcurrentHashMap<String,ReentrantLock> locks=new ConcurrentHashMap<>();
        public ReentrantLock getLock(String spotId){return locks.computeIfAbsent(spotId,k->new ReentrantLock());}
    }
    public interface PaymentService { boolean processPayment(String ticketId, BigDecimal amount); }
    public static final class SuccessfulPaymentService implements PaymentService { public boolean processPayment(String id,BigDecimal amount){return true;} }
    public interface TicketRepository { void save(Ticket t); Optional<Ticket> findById(String id); Optional<Ticket> findActiveByVehicle(String registration); }
    public static final class InMemoryTicketRepository implements TicketRepository {
        private final ConcurrentHashMap<String,Ticket> tickets=new ConcurrentHashMap<>();
        public void save(Ticket t){if(tickets.putIfAbsent(t.id,t)!=null)throw new IllegalStateException("Duplicate ticket");}
        public Optional<Ticket> findById(String id){return Optional.ofNullable(tickets.get(id));}
        public Optional<Ticket> findActiveByVehicle(String reg){return tickets.values().stream().filter(t->t.vehicle.registrationNumber().equalsIgnoreCase(reg)).filter(t->t.getStatus()==TicketStatus.ACTIVE).findFirst();}
    }

    public static final class ParkingService {
        private final ParkingLot lot; private final SpotAllocationStrategy allocator; private final PricingStrategyProvider pricing;
        private final PaymentService payments; private final TicketRepository tickets; private final SpotLockManager locks;
        public ParkingService(ParkingLot lot,SpotAllocationStrategy allocator,PricingStrategyProvider pricing,PaymentService payments,TicketRepository tickets,SpotLockManager locks){this.lot=lot;this.allocator=allocator;this.pricing=pricing;this.payments=payments;this.tickets=tickets;this.locks=locks;}
        public Ticket parkVehicle(Vehicle vehicle,String entryGateId,PricingType pricingType){
            Objects.requireNonNull(vehicle);Objects.requireNonNull(pricingType);
            ParkingGate gate=lot.gates().stream().filter(g->g.id().equals(entryGateId)&&g.type()==GateType.ENTRY).findFirst().orElseThrow(()->new IllegalArgumentException("Invalid entry gate"));
            if(tickets.findActiveByVehicle(vehicle.registrationNumber()).isPresent())throw new IllegalStateException("Vehicle already parked");
            List<ParkingSpot> all=lot.floors().stream().flatMap(f->f.spots().stream()).toList();
            for(ParkingSpot spot:allocator.findCandidates(vehicle,all,gate)){
                ReentrantLock lock=locks.getLock(spot.id);lock.lock();try{
                    if(!spot.isAvailable())continue;
                    if(tickets.findActiveByVehicle(vehicle.registrationNumber()).isPresent())throw new IllegalStateException("Vehicle already parked");
                    spot.park(vehicle);Ticket ticket=new Ticket(UUID.randomUUID().toString(),vehicle,spot,gate,LocalDateTime.now(),pricingType);
                    try{tickets.save(ticket);return ticket;}catch(RuntimeException e){spot.release();throw e;}
                }finally{lock.unlock();}
            }
            throw new IllegalStateException("No compatible spot available");
        }
        public BigDecimal unparkVehicle(String ticketId,String exitGateId){
            lot.gates().stream().filter(g->g.id().equals(exitGateId)&&g.type()==GateType.EXIT).findFirst().orElseThrow(()->new IllegalArgumentException("Invalid exit gate"));
            Ticket ticket=tickets.findById(ticketId).orElseThrow(()->new IllegalArgumentException("Invalid ticket"));ParkingSpot spot=ticket.spot;
            ReentrantLock lock=locks.getLock(spot.id);lock.lock();try{
                if(ticket.getStatus()!=TicketStatus.ACTIVE)throw new IllegalStateException("Ticket already completed");
                BigDecimal fee=pricing.get(ticket.pricingType).calculateFee(ticket.vehicle,ticket.entryTime,LocalDateTime.now());
                if(!payments.processPayment(ticket.id,fee))throw new IllegalStateException("Payment failed");
                spot.release();ticket.complete();return fee;
            }finally{lock.unlock();}
        }
        public List<ParkingSpot> getAvailableSpots(String floorId,VehicleType vehicleType){
            ParkingFloor floor=lot.floors().stream().filter(f->f.id().equals(floorId)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown floor"));
            return floor.spots().stream().filter(ParkingSpot::isAvailable).filter(s->switch(vehicleType){case BIKE->true;case CAR->s.type==SpotType.CAR||s.type==SpotType.TRUCK;case TRUCK->s.type==SpotType.TRUCK;}).toList();
        }
    }
}
