SRC = src
BUILD = build

build:
	mkdir -p $(BUILD)
	find $(SRC) -name "*.java" -exec javac -d $(BUILD) {} +

run: build
	java -cp $(BUILD) Main.Main

clean:
	rm -rf $(BUILD)