#!/bin/bash

# create a network for the infobutton project
docker network create uauthorbotNetwork

# stop running container
docker container stop postgres-uauthorbotdb

# remove the container anticpating rebuild
docker container rm postgres-uauthorbotdb

# Remove image of the container
docker image rm utahbmi/postgres-uauthorbotdb

# Rebuild the image of the container using Dockerfile
docker build -t utahbmi/postgres-uauthorbotdb .

# Create a new container from the image
docker run -p 5432:5432 --name postgres-uauthorbotdb -d \
       --network uauthorbotNetwork \
       --network-alias uauthorbotdb \
       utahbmi/postgres-uauthorbotdb \