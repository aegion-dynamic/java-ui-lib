.PHONY: all compile run clean

MAIN := com.ecs.display.EcsView
JAR  := target/java-ui-1.0.jar

# JDK 17+ rejects -source 1.6; prefer JDK 8 when present.
JAVA_HOME ?= $(shell /usr/libexec/java_home -v 1.8 2>/dev/null)
export JAVA_HOME

# Default: build the latest sources, then launch the UI.
all: run

compile:
	mvn -q package

run: compile
	java -jar $(JAR)

clean:
	mvn -q clean
