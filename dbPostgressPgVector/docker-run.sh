# Create a new container from the image
docker run -p 5422:5432 --name uauthorbot-vector-db -d \
       --network uauthorbotNetwork \
       --network-alias uauthorbotdb \
       uauthorbot/uauthorbot-vector-db