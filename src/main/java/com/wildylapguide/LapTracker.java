package com.wildylapguide;

import java.util.EnumSet;
import java.util.Set;

/**
 * Works out which step of the lap comes next. Has no client dependencies so the rules can be unit tested.
 *
 * A step only counts once the game confirms it (Agility xp, or a chat message), never on the click alone,
 * because every obstacle except the pipe and the rocks can be failed.
 */
class LapTracker
{
	/** Ticks outside the course before progress is dropped. */
	private static final int LEAVE_TICKS = 3;
	/** Ticks at the start area with a lap unfinished before it is treated as abandoned. */
	private static final int ABANDON_TICKS = 5;
	/** Ticks standing still before a started crossing is assumed to have been cancelled. */
	private static final int IDLE_TICKS = 12;
	/** Ticks stood beside the dispenser after tagging it before moving on without a chat reply. */
	private static final int TAG_TICKS = 3;
	/** The xp drop and the chat message of one lap arrive within this many ticks of each other. */
	private static final int SAME_LAP_TICKS = 10;
	private static final int LOGOUT_STREAK_LOSS = 10;

	private boolean useDispenser;
	private final Set<CourseStep> clicked = EnumSet.noneOf(CourseStep.class);

	private CourseArea area = CourseArea.OUTSIDE;
	private CourseStep next;
	private CourseStep lastClicked;
	/** True when {@link #next} was guessed from position, e.g. after logging in halfway round. */
	private boolean guessed;
	private boolean crossing;
	private boolean redeeming;
	/** The pit ladder comes up on the far side of the ropeswing, so the player has to walk back round first. */
	private boolean walkingBack;

	private int tick;
	private int lastLapTick = -SAME_LAP_TICKS;
	private int ticksOutside;
	private int ticksAtStart;
	private int ticksIdle;
	private int ticksTagging;
	private int lastX;
	private int lastY;

	/** When the current lap began, or -1 if its start was missed or it was interrupted. */
	private int lapStartTick = -1;

	private LapStats session = new LapStats();
	private LapStats allTime = new LapStats();
	/** Reward streak, or -1 while unknown. */
	private int streak = -1;

	LapTracker(boolean useDispenser)
	{
		this.useDispenser = useDispenser;
	}

	/** @param nearNext whether the player is beside the object of the next step */
	void onTick(int x, int y, int plane, boolean nearNext)
	{
		tick++;
		ticksIdle = x == lastX && y == lastY ? ticksIdle + 1 : 0;
		lastX = x;
		lastY = y;
		area = CourseArea.at(x, y, plane);

		if (area == CourseArea.OUTSIDE)
		{
			if (++ticksOutside >= LEAVE_TICKS && next != null)
			{
				setNext(null);
				clicked.clear();
				lastClicked = null;
				streak = 0;
				lapStartTick = -1;
			}
			return;
		}
		ticksOutside = 0;
		session.courseTicks++;
		allTime.courseTicks++;

		if (area == CourseArea.DUNGEON)
		{
			onFail();
			walkingBack = next == CourseStep.ROPESWING;
			return;
		}

		if (next == null)
		{
			setNext(guessFrom(area));
			guessed = area != CourseArea.START;
		}

		if (crossing && ticksIdle >= IDLE_TICKS)
		{
			crossing = false;
		}
		else if (!crossing && !walkingBack && nearNext && next != CourseStep.DISPENSER && clicked.contains(next) && ticksIdle < IDLE_TICKS)
		{
			crossing = true;
		}

		if (next == CourseStep.DISPENSER && nearNext && clicked.contains(CourseStep.DISPENSER))
		{
			if (++ticksTagging >= TAG_TICKS)
			{
				onDispenserTagged();
			}
		}
		else
		{
			ticksTagging = 0;
		}

		// Back at the start with obstacles still to do: this lap cannot be finished, so begin a new one.
		boolean midLap = next.ordinal() > CourseStep.PIPE.ordinal();
		ticksAtStart = area == CourseArea.START && midLap ? ticksAtStart + 1 : 0;
		if (ticksAtStart >= ABANDON_TICKS)
		{
			clicked.clear();
			setNext(CourseStep.PIPE);
			guessed = false;
			lapStartTick = -1;
		}
	}

	void onClick(CourseStep step)
	{
		redeeming = false;
		if (step == CourseStep.PIPE && next == CourseStep.ROPESWING && area != CourseArea.START)
		{
			// The far end of the pipe cannot be entered, clicking it only walks the player back to the ropeswing.
			return;
		}
		lastClicked = step;
		clicked.add(step);
		ticksIdle = 0;
		if (step == CourseStep.PIPE && next == CourseStep.DISPENSER)
		{
			// The player chose to skip the dispenser.
			setNext(CourseStep.PIPE);
		}
	}

	/** The player is on the side the ropeswing is used from. */
	void onNearPipeExit()
	{
		walkingBack = false;
	}

	/** Redeeming tickets gives Agility xp that must not be mistaken for an obstacle. */
	void onRedeemClicked()
	{
		redeeming = true;
	}

	/** @return the obstacle this finished, or null if the xp came from something else */
	CourseStep onAgilityXp()
	{
		if (next == null || redeeming || area == CourseArea.OUTSIDE)
		{
			return null;
		}

		CourseStep finished = null;
		if (clicked.contains(next) && next != CourseStep.DISPENSER)
		{
			finished = next;
		}
		else if (lastClicked == CourseStep.PIPE || (guessed && lastClicked != null && lastClicked != CourseStep.DISPENSER))
		{
			finished = lastClicked;
		}

		if (finished != null)
		{
			complete(finished);
		}
		return finished;
	}

	/** The game announced a finished lap, which is always right whatever was tracked so far. */
	void onLapMessage()
	{
		lapDone();
	}

	void onStreakMessage(int value)
	{
		streak = value;
		session.bestStreak = Math.max(session.bestStreak, value);
		allTime.bestStreak = Math.max(allTime.bestStreak, value);
		lapDone();
	}

	void onDispenserReply()
	{
		if (clicked.contains(CourseStep.DISPENSER))
		{
			onDispenserTagged();
		}
	}

	void onFail()
	{
		crossing = false;
		// Removing the click makes sure one fall is only counted once.
		if (next != null && clicked.remove(next))
		{
			session.addFall(next);
			allTime.addFall(next);
		}
	}

	void onLogout()
	{
		if (streak > 0)
		{
			streak = Math.max(0, streak - LOGOUT_STREAK_LOSS);
		}
		crossing = false;
		lapStartTick = -1;
		clicked.clear();
	}

	/** Sets the totals to add to, which belong to the saved logs. */
	void setStats(LapStats session, LapStats allTime)
	{
		this.session = session;
		this.allTime = allTime;
	}

	void countXp(int gained)
	{
		if (area != CourseArea.OUTSIDE && !redeeming)
		{
			session.xp += gained;
			allTime.xp += gained;
		}
	}

	void setUseDispenser(boolean useDispenser)
	{
		this.useDispenser = useDispenser;
		if (!useDispenser && next == CourseStep.DISPENSER)
		{
			setNext(CourseStep.PIPE);
		}
	}

	private void onDispenserTagged()
	{
		clicked.remove(CourseStep.DISPENSER);
		if (next == CourseStep.DISPENSER)
		{
			setNext(CourseStep.PIPE);
		}
	}

	private void complete(CourseStep step)
	{
		clicked.remove(step);
		if (step == CourseStep.ROCKS)
		{
			lapDone();
			return;
		}
		if (step == CourseStep.PIPE)
		{
			guessed = false;
		}
		setNext(CourseStep.values()[step.ordinal() + 1]);
	}

	private void lapDone()
	{
		if (tick - lastLapTick < SAME_LAP_TICKS)
		{
			return;
		}
		lastLapTick = tick;
		session.laps++;
		allTime.laps++;
		if (lapStartTick >= 0)
		{
			session.addTimedLap(tick - lapStartTick);
			allTime.addTimedLap(tick - lapStartTick);
		}
		lapStartTick = tick;
		guessed = false;
		// Keep an early click on the next step, players often queue it while climbing.
		clicked.retainAll(EnumSet.of(CourseStep.DISPENSER, CourseStep.PIPE));
		setNext(firstStep());
	}

	private void setNext(CourseStep step)
	{
		next = step;
		crossing = false;
		walkingBack = false;
		ticksTagging = 0;
		ticksAtStart = 0;
	}

	private CourseStep firstStep()
	{
		return useDispenser ? CourseStep.DISPENSER : CourseStep.PIPE;
	}

	private CourseStep guessFrom(CourseArea area)
	{
		switch (area)
		{
			case NORTH_EAST:
				return CourseStep.STEPPING_STONES;
			case NORTH_WEST:
				return CourseStep.LOG_BALANCE;
			case WEST:
				return CourseStep.ROCKS;
			case MIDDLE:
				return CourseStep.ROPESWING;
			default:
				return firstStep();
		}
	}

	CourseArea getArea()
	{
		return area;
	}

	/** The step to do now, or null when not on the course. */
	CourseStep getNext()
	{
		return next;
	}

	/** The step to look at: while crossing an obstacle, that is already the one after it. */
	CourseStep getHighlighted()
	{
		if (next == null || !crossing)
		{
			return next;
		}
		return next == CourseStep.ROCKS ? firstStep() : CourseStep.values()[next.ordinal() + 1];
	}

	boolean isCrossing()
	{
		return crossing;
	}

	/** Whether to head for the far end of the pipe before trying the ropeswing again. */
	boolean isWalkingBack()
	{
		return walkingBack;
	}

	/** @return ticks since the current lap began, or -1 if its start was missed */
	int getLapTicks()
	{
		return lapStartTick < 0 ? -1 : tick - lapStartTick;
	}

	LapStats getSession()
	{
		return session;
	}

	int getStreak()
	{
		return streak;
	}
}
