# Create a new container from the image
docker run -p 5432:5432 --name uauthorbot-db -d \
       --network uauthorbotNetwork \
       --network-alias uauthorbotdb \
       uauthorbot/uauthorbot-db