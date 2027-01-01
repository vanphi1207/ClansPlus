package com.cortezromeo.clansplus.task;

import java.time.Instant;
import com.cortezromeo.clansplus.util.ScheduleUtil;
import com.cortezromeo.clansplus.Settings;
import com.cortezromeo.clansplus.ClansPlus;
import com.cortezromeo.clansplus.clan.EventManager;
import com.tcoded.folialib.wrapper.task.WrappedTask;

import java.util.List;

public class EventTask implements Runnable {

    private WrappedTask eventTask;

    private Instant lastCheck = Instant.now();

    public EventTask() {
        this.eventTask = ClansPlus.support.getFoliaLib().getScheduler().runTimer(this, 1, 20L);
    }

    @Override
    public void run() {
        Instant now = Instant.now();
        Instant previous = lastCheck;
        lastCheck = now;

        // war event
        List<String> warEventTimeFrame = EventManager.getWarEvent().EVENT_TIME_FRAME;
        if (EventManager.getWarEvent().ENABLED) {
            for (String timeFrame : warEventTimeFrame) {
                if (ScheduleUtil.isDue(timeFrame, previous, now, Settings.TIME_ZONE.toZoneId()) && !EventManager.getWarEvent().isStarting()) {
                    EventManager.getWarEvent().runEvent(true);
                }
            }
        }
    }

    public WrappedTask getEventTask() {
        return eventTask;
    }

}
