# 1. RabbitMQ
docker compose up -d

# 2. Infrastructure
cd eureka-server  && mvn spring-boot:run &
cd config-server  && mvn spring-boot:run &

# 3. Services métier (après Eureka)
cd service-table        && mvn spring-boot:run &
cd service-reservation  && mvn spring-boot:run &
cd service-notification && mvn spring-boot:run &

# 4. Gateway (en dernier)
cd api-gateway && mvn spring-boot:run