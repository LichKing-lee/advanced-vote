# Guide
## Repository
spring-data-mongo 에서 제공하는 MongoRepository 를 사용하지 않고, Repository 인터페이스를 사용합니다.  
MongoRepository 는 더 많은 기능을 제공하지만, 필요하지 않은 기능들도 노출하게 됩니다. 이를 방지하기 위해 spring-data 의 Repository 를 상속합니다.  