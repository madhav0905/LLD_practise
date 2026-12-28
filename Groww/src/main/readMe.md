
Product 
-id 
-name
-title 

Invetory -> id x no of units 
pid 
price
stockleft

Order
id 
List<itemcart>  items
total price
created at 
status -> created , cacncalled 
payment 

paymet 
id 
payment method
created 
status
total amout 


Main -> OrderMangager -> create order 



create order 
-> validate the input 
-> check inventory 

payment call pay this 
create order and update the inventory 



cancel order
validate input 
order -> pi
restore the inventory


Basic Prompt
Create a java project with the following structure:
- src/main/java
- we will have a entity package, enums package, service pakge which will hae the repsotiories interfaces for each of the entities and a main class which we will use for main functionaility .
- we are creating order management system, so we have order class, product class, inventory class, payment class and order manager class which will have the main functionality of creating and cancelling the order.
- we need to provide create order , cancel order and ger order detailsfor order service
- for product service we will have add. edit product 
- same for payment service we will have add, edit payment status  and get payment details
- we will have inventory class which will have the product id and number of units available in the inventory. we will have add, edit and get inventory details for inventory service.
- we will have order class which has list of items in the order, total price, created at and status of the order. we will have create order, cancel order and get order details for order service.
- Use interfaces for the services and implement them in the service package.
- Use payment method as an enum which will have different payment methods like credit card, debit card, net banking etc. and mock for that function 
- Use custom exception for handling errors like product not found, inventory not sufficient, payment failed etc.
- Use lombok for getters and setters and constructors.
- have a validtor class which will validate the input for creating and cancelling the order.
- Use BigDecimal for price and total amount fields in the classes.
- Use LocalDateTime for created at field in the classes.
- Use streams and lambdas for processing collections where applicable.
- Dont overengineer the solution, keep it simple and easy to understand.
- Use Design patterns where applicable like factory pattern for creating payment methods, strategy pattern for different payment processing strategies etc.



Prompt 2
change this repostiory to use depdency injection over create concerte classses so we wil have flexbility to change th emain class later


Prompt 3 

- use mvc pattern for the project structure and have separate packages for controller, service and repository. The controller package will have classes which will handle the incoming requests and call the appropriate service methods. The service package will have the business logic and will call the repository methods to interact with the database. The repository package will have interfaces for each entity and their implementations which will interact with the database. Use dependency injection to inject the service classes into the controller classes and the repository classes into the service classes.
- have lock at the inventory level to prevent race conditions when multiple threads try to create orders for the same product.
- write all covered cases -> get by order , create order, cancel order, and we will have a multiple  inventory for a product and 2 threads create a order scenario in main class and test the functionality of the project so our test case coverage shoudl be >80 percent .
- Also have a failure cases in payment process mock  return may be use random return true or false. 
