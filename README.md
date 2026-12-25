# Wildy Lap Guide

A RuneLite plugin for the Wilderness Agility Course. It shows where you are in the lap, what to click next, and what the agility dispenser has given you.

## Features

- **Next step highlight.** Green is the obstacle to do now. Turn on "Show other obstacles" to see the rest in orange.
- **Predictable Obstacle Mode.** While you cross an obstacle, a ghost of the next one shows where it will appear on screen once you land, so your mouse can already be there. This includes the dispenser while you climb the rocks. It can be slightly off just after you move or zoom the camera, until you have stood still for a moment.
- **Your colors.** Set the color and opacity of each highlight. Zero opacity hides it.
- **Dispenser included.** Tagging the dispenser is the first step of each lap. It lights up blue only once the lap is done and it is ready to tag. Turn this off if you do not use it.
- **Failed obstacles.** A step only counts once the game confirms it, so a failed obstacle stays highlighted. If you fall into the pit, the ladder out is highlighted. After a ropeswing fall the far end of the pipe is highlighted next, to bring you back to the right side of the swing. The ropeswing lights up once you are there.
- **Joins mid-lap.** Log in or enable the plugin halfway round and it works out your next step from where you are standing.
- **Loot tracking.** The side panel lists dispenser loot for this session and for all time, less any 150,000 coin fees paid. Prices are picked for you: High Alchemy for ironmen, Grand Exchange for everyone else. You can also choose one yourself.
- **Unbanked loot.** See how much dispenser loot you have received since you last opened a bank or deposit box. It turns red once it reaches an amount you choose.
- **Deaths count.** Unbanked loot you were carrying when you died in the Wilderness is taken off your profit, so the number is what you really made. You can turn this off.
- **Statistics.** Laps, lap times, best streak, XP, falls per obstacle, profit rates, and the laps and time left to your next Agility level.
- **Sessions that last.** A session carries on through world hops, logging out and restarting RuneLite, until you press Reset session.
- **Lap box.** Shows the next step, laps, streak, current lap time, profit, profit per hour, XP per hour and unbanked loot. Hide any row you do not want. Hourly rates count time on the course only.

The plugin only draws highlights and reads game messages. It never clicks for you, and all data stays in your RuneLite profile.

## Using it with other plugins

RuneLite's own Agility plugin also highlights these obstacles. If you see two highlights, turn off "Show clickboxes" in its settings.

## Development

Run `gradlew run` to start a development client with the plugin loaded, and `gradlew test` to run the tests.

## Credits

Inspired by [Rooftop Agility Improved](https://github.com/TicTac7x/runelite-plugins) by TicTac7x.

Predictable Obstacle Mode is adapted from [Rooftop Guide](https://github.com/glurftgim/rooftop-guide) by glurftgim, which uses the camera method from [rooftop-obstacle-preview](https://github.com/burkeg/rooftop-obstacle-preview) by burkeg. See THIRD_PARTY_NOTICES.md.
