FROM python:3.8-slim

MAINTAINER Emerson Borsato <emerson.borsato@utah.edu>

RUN python -m pip install rasa

WORKDIR /app
COPY . .

RUN rasa train nlu

USER 1001

ENTRYPOINT ["rasa"]

# do we need cors when running on a container??
CMD ["run", "--enable-api", "--port", "5005", "--endpoints", "endpoints.yml" ]
