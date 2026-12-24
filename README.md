# Wildy Lap Guide

A RuneLite plugin for the Wilderness Agility Course. It shows where you are in the lap, what to click next, and what the agility dispenser has given you.

## Features

- **Next step highlight.** Green is the step to do now. Yellow-green is the one after it, shown while you are still crossing. Turn on "Show other obstacles" to see the rest in orange.
- **Your colors.** Set the color and opacity of each highlight. Zero opacity hides it.
- **Dispenser included.** Tagging the dispenser is the first step of each lap. Turn this off if you do not use it.
- **Failed obstacles.** A step only counts once the game confirms it, so a failed obstacle stays highlighted. If you fall into the pit, the ladder out is highlighted.
- **Joins mid-lap.** Log in or enable the plugin halfway round and it works out your next step from where you are standing.
- **Loot tracking.** The side panel lists dispenser loot for this session and for all time, valued by Grand Exchange or High Alchemy price, less any 150,000 coin fees paid.
- **Lap box.** Shows the next step, session laps, reward streak, profit and profit per hour (time on the course only).

The plugin only draws highlights and reads game messages. It never clicks for you, and all data stays in your RuneLite profile.

## Development

Run `gradlew run` to start a development client with the plugin loaded, and `gradlew test` to run the tests.

## Credits

Inspired by [Rooftop Agility Improved](https://github.com/TicTac7x/runelite-plugins) by TicTac7x.
