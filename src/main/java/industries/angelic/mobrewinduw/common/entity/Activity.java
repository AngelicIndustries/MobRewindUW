package industries.angelic.mobrewinduw.common.entity;

/** When a species is awake, in world time; outside it, it sleeps. */
public enum Activity {

    /** 7 AM to 10 PM. */
    DIURNAL(1000, 16000),
    /** 7 PM to 10 AM. */
    NOCTURNAL(13000, 4000),
    /** 2 PM to 5 AM. */
    CREPUSCULAR(8000, 23000),
    /** Naps at random through the day. */
    CATHEMERAL(-1, -1);

    final int wakeUp, sleep;

    Activity(int wakeUp, int sleep) {
        this.wakeUp = wakeUp;
        this.sleep = sleep;
    }

    boolean isActive(long dayTime, int age) {
        if (this == CATHEMERAL) return age % 17000 < 3000;
        long time = dayTime % 24000;
        return wakeUp > sleep ? time > wakeUp || time < sleep : time > wakeUp && time < sleep;
    }
}
