package com.example.splitwise.strategy.split;
import java.math.*; import java.util.*; import com.example.splitwise.model.SplitType;
final class Checks {
 static void base(BigDecimal t,List<String> ids){if(t==null||t.signum()<=0||t.scale()>2)throw new IllegalArgumentException("Total must be positive, max 2 decimals");if(ids==null||ids.isEmpty()||new HashSet<>(ids).size()!=ids.size())throw new IllegalArgumentException("Participants required and unique");}
 static void keys(List<String> ids,Map<String,BigDecimal> v){if(v==null||!v.keySet().equals(new HashSet<>(ids)))throw new IllegalArgumentException("Values must match participants exactly");}
}
class EqualSplit implements SplitStrategy {
 public void validate(BigDecimal t,List<String> ids,Map<String,BigDecimal> v){Checks.base(t,ids);if(v!=null&&!v.isEmpty())throw new IllegalArgumentException("Equal split takes no values");}
 public Map<String,BigDecimal> calculateShares(BigDecimal t,List<String> ids,Map<String,BigDecimal> v){validate(t,ids,v);long cents=t.movePointRight(2).longValueExact(),base=cents/ids.size(),rem=cents%ids.size();Map<String,BigDecimal> out=new LinkedHashMap<>();for(int i=0;i<ids.size();i++)out.put(ids.get(i),BigDecimal.valueOf(base+(i<rem?1:0),2));return out;}
}
class ExactSplit implements SplitStrategy {
 public void validate(BigDecimal t,List<String> ids,Map<String,BigDecimal> v){Checks.base(t,ids);Checks.keys(ids,v);BigDecimal sum=BigDecimal.ZERO;for(String id:ids){BigDecimal a=v.get(id);if(a==null||a.signum()<0||a.scale()>2)throw new IllegalArgumentException("Invalid exact amount");sum=sum.add(a);}if(sum.compareTo(t)!=0)throw new IllegalArgumentException("Exact shares must sum to total");}
 public Map<String,BigDecimal> calculateShares(BigDecimal t,List<String> ids,Map<String,BigDecimal> v){validate(t,ids,v);Map<String,BigDecimal> out=new LinkedHashMap<>();ids.forEach(id->out.put(id,v.get(id).setScale(2)));return out;}
}
class PercentageSplit implements SplitStrategy {
 public void validate(BigDecimal t,List<String> ids,Map<String,BigDecimal> v){Checks.base(t,ids);Checks.keys(ids,v);BigDecimal sum=BigDecimal.ZERO;for(String id:ids){BigDecimal p=v.get(id);if(p==null||p.signum()<0||p.compareTo(new BigDecimal("100"))>0)throw new IllegalArgumentException("Invalid percentage");sum=sum.add(p);}if(sum.compareTo(new BigDecimal("100"))!=0)throw new IllegalArgumentException("Percentages must sum to 100");}
 public Map<String,BigDecimal> calculateShares(BigDecimal t,List<String> ids,Map<String,BigDecimal> v){validate(t,ids,v);long total=t.movePointRight(2).longValueExact(),used=0;Map<String,Long> cents=new LinkedHashMap<>();Map<String,BigDecimal> rems=new HashMap<>();for(String id:ids){BigDecimal raw=BigDecimal.valueOf(total).multiply(v.get(id)).divide(new BigDecimal("100"),12,RoundingMode.HALF_UP);long whole=raw.setScale(0,RoundingMode.DOWN).longValueExact();cents.put(id,whole);rems.put(id,raw.subtract(BigDecimal.valueOf(whole)));used+=whole;}List<String> order=new ArrayList<>(ids);order.sort((a,b)->{int c=rems.get(b).compareTo(rems.get(a));return c!=0?c:a.compareTo(b);});for(int i=0;i<total-used;i++)cents.put(order.get(i),cents.get(order.get(i))+1);Map<String,BigDecimal> out=new LinkedHashMap<>();ids.forEach(id->out.put(id,BigDecimal.valueOf(cents.get(id),2)));return out;}
}
public class SplitStrategies {
 public static SplitStrategy create(SplitType type){return switch(type){case EQUAL->new EqualSplit();case EXACT->new ExactSplit();case PERCENTAGE->new PercentageSplit();};}
}
