.PHONY: all build test clean lint format check assemble release

GRADLE_CMD ?= ./gradlew

all: build

check: build lint test

build:
	$(GRADLE_CMD) assembleDebug

test:
	$(GRADLE_CMD) test

lint:
	$(GRADLE_CMD) ktlintCheck

format:
	$(GRADLE_CMD) ktlintFormat

clean:
	$(GRADLE_CMD) clean

assemble:
	$(GRADLE_CMD) assemble
