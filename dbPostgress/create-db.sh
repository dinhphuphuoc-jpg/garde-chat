#!/bin/bash

# stop running container
docker container stop uauthorbotdb

# remove the container anticpating rebuild
docker container rm uauthorbotdb

# Remove image of the container
docker image rm utahbmi/mysql-uauthorbotdb

# Rebuild the image of the container using Dockerfile
docker build -t utahbmi/mysql-uauthorbotdb .

# Create a new container from the image
docker run -p 3306:3306 --name uauthorbotdb -d utahbmi/mysql-uauthorbotdb
