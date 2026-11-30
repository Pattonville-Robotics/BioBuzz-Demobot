package org.firstinspires.ftc.teamcode;

/*
     * This class encapsulates all the fields that will go into the datalog.
     */
    public class DecodeDatalog
    {
        // The underlying datalogger object - it cares only about an array of loggable fields
        private final Datalogger datalogger;

        // These are all of the fields that we want in the datalog.
        // Note that order here is NOT important. The order is important in the setFields() call below
        public Datalogger.GenericField opModeStatus = new Datalogger.GenericField("OpModeStatus");
        public Datalogger.GenericField loopCounter  = new Datalogger.GenericField("Loop Counter");
        public Datalogger.GenericField topDistance  = new Datalogger.GenericField("Top Distance");
        public Datalogger.GenericField lowerDistance  = new Datalogger.GenericField("Lower Distance");
        public Datalogger.GenericField rampState  = new Datalogger.GenericField("Ramp State");
        public Datalogger.GenericField slot  = new Datalogger.GenericField("Slot");
        public Datalogger.GenericField ballShootState  = new Datalogger.GenericField("ballShootState");
        public Datalogger.GenericField X  = new Datalogger.GenericField("X");
        public Datalogger.GenericField Y  = new Datalogger.GenericField("Y");
        public Datalogger.GenericField ballInSlot  = new Datalogger.GenericField("ballInSlot");
        public Datalogger.GenericField ballInLower  = new Datalogger.GenericField("ballInSlot");
        public Datalogger.GenericField ballDropIsDown  = new Datalogger.GenericField("ballDropIsDown");
        public Datalogger.GenericField shooterTicks  = new Datalogger.GenericField("Shooter Ticks");
        public Datalogger.GenericField shooterVelocity  = new Datalogger.GenericField("Shooter Velocity");
        public Datalogger.GenericField pathState  = new Datalogger.GenericField("pathState");
        public Datalogger.GenericField rotateTimer  = new Datalogger.GenericField("rotateTimer");

        public DecodeDatalog(String name)
        {
            // Build the underlying datalog object
            datalogger = new Datalogger.Builder()

                    // Pass through the filename
                    .setFilename(name)

                    // Request an automatic timestamp field
                    .setAutoTimestamp(Datalogger.AutoTimestamp.DECIMAL_SECONDS)

                    // Tell it about the fields we care to log.
                    // Note that order *IS* important here! The order in which we list
                    // the fields is the order in which they will appear in the log.
                    .setFields(
                            opModeStatus,
                            loopCounter,
                            topDistance,
                            lowerDistance,
                            rampState,
                            slot,
                            ballShootState,
                            X,
                            Y,
                            ballInSlot,
                            ballInLower,
                            ballDropIsDown,
                            shooterTicks,
                            shooterVelocity,
                            pathState,
                            rotateTimer
                    )
                    .build();
        }

        // Tell the datalogger to gather the values of the fields
        // and write a new line in the log.
        public void writeLine()
        {
            datalogger.writeLine();
        }
    }

