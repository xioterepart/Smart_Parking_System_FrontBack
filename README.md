npm run dev

mvn -pl :discovery-server spring-boot:run
mvn -pl :api-gateway spring-boot:run
mvn -pl :parking-service spring-boot:run
mvn -pl :reservation-service spring-boot:run
mvn -pl :notification-service spring-boot:run