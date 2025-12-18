npm run dev

mvn -pl :parking-service spring-boot:run    #serves /api on 8081
mvn -pl :reservation-service spring-boot:run   #serves /reservations on 8082
mvn -pl :notification-service spring-boot:run

mvn -pl :discovery-server spring-boot:run
mvn -pl :api-gateway spring-boot:run
mvn -pl :parking-service spring-boot:run
mvn -pl :reservation-service spring-boot:run
mvn -pl :notification-service spring-boot:run