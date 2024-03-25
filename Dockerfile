FROM amazoncorretto:11
# Add Maintainer Info
LABEL maintainer="emerson.borsato@utah.edu"
COPY target/uauthorbot-1.0-SNAPSHOT.jar /usr/app/app.jar
RUN mkdir -p /temp
WORKDIR /usr/app
ENV JAVA_OPTS="-Xmx4g"
CMD java $JAVA_OPTS -jar app.jar