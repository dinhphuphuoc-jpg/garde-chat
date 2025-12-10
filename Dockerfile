FROM amazoncorretto:21
# Add Maintainer Info
LABEL maintainer="emerson.borsato@utah.edu"
COPY server/target/uauthorbot-1.0-SNAPSHOT.jar /usr/app/app.jar
COPY README.md /usr/app/README.md
COPY server/src/main/resources/application.properties /usr/app/application.properties
RUN mkdir -p /temp
WORKDIR /usr/app
ENV JAVA_OPTS="-Xmx4g"
CMD java $JAVA_OPTS -jar app.jar --spring.config.location=file:/usr/app/,file:///shared/uauthorbot/properties/ > username=admin password=secret123 title=testbottitle urlId=testbot openaiapikey=openaiapikey importfile=/shared/uauthorbot/botImport/botImportContent.json