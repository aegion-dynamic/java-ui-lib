package com.ecs.display.model;

/**
 * Torpedo Parameters.
 * Each row has an output (the grey cell) and, on most rows, an input (the white cell or the drop-down).
 * Homing Contact and Battery Voltage have an output only.
 * Values are the text in the cell. Use {@link Convert} for numbers.
 */
public class TorpedoParameters {

    private String enableDistOutput = "";
    private String enableDistInput = "";
    private String saPatternOutput = "";
    private String saPatternInput = "";
    private String saWidthOutput = "";
    private String saWidthInput = "";
    private String saLengthOutput = "";
    private String saLengthInput = "";
    private String ashOutput = "";
    private String ashInput = "";
    private String udlOutput = "";
    private String udlInput = "";
    private String ldlOutput = "";
    private String ldlInput = "";
    private String achmOutput = "";
    private String achmInput = "";
    private String acousticModeOutput = "";
    private String acousticModeInput = "";
    private String attackModeOutput = "";
    private String attackModeInput = "";
    private String wakeSensOutput = "";
    private String wakeSensInput = "";
    private String fuseOutput = "";
    private String fuseInput = "";
    private String homeEnabOutput = "";
    private String homeEnabInput = "";
    private String intGuideModeOutput = "";
    private String intGuideModeInput = "";
    private String torpedoStopOutput = "";
    private String torpedoStopInput = "";
    private String homingContactOutput = "";
    private String batteryVoltageOutput = "";
    private String motorCurrentOutput = "";
    private String motorCurrentInput = "";
    private String focRecapOutput = "";
    private String focRecapInput = "";
    private String binPressureOutput = "";
    private String binPressureInput = "";
    private String acchmEchoOutput = "";
    private String acchmEchoInput = "";

    /** Enable Dist grey cell. */
    public String getEnableDistOutput() {
        return enableDistOutput;
    }

    /** Sets Enable Dist grey cell. */
    public void setEnableDistOutput(String enableDistOutput) {
        this.enableDistOutput = enableDistOutput;
    }

    /** Enable Dist white cell. */
    public String getEnableDistInput() {
        return enableDistInput;
    }

    /** Sets Enable Dist white cell. */
    public void setEnableDistInput(String enableDistInput) {
        this.enableDistInput = enableDistInput;
    }

    /** SA Pattern grey cell. */
    public String getSaPatternOutput() {
        return saPatternOutput;
    }

    /** Sets SA Pattern grey cell. */
    public void setSaPatternOutput(String saPatternOutput) {
        this.saPatternOutput = saPatternOutput;
    }

    /** SA Pattern selected row. */
    public String getSaPatternInput() {
        return saPatternInput;
    }

    /** Sets SA Pattern selected row. */
    public void setSaPatternInput(String saPatternInput) {
        this.saPatternInput = saPatternInput;
    }

    /** SA Width grey cell. */
    public String getSaWidthOutput() {
        return saWidthOutput;
    }

    /** Sets SA Width grey cell. */
    public void setSaWidthOutput(String saWidthOutput) {
        this.saWidthOutput = saWidthOutput;
    }

    /** SA Width white cell. */
    public String getSaWidthInput() {
        return saWidthInput;
    }

    /** Sets SA Width white cell. */
    public void setSaWidthInput(String saWidthInput) {
        this.saWidthInput = saWidthInput;
    }

    /** SA Length grey cell. */
    public String getSaLengthOutput() {
        return saLengthOutput;
    }

    /** Sets SA Length grey cell. */
    public void setSaLengthOutput(String saLengthOutput) {
        this.saLengthOutput = saLengthOutput;
    }

    /** SA Length white cell. */
    public String getSaLengthInput() {
        return saLengthInput;
    }

    /** Sets SA Length white cell. */
    public void setSaLengthInput(String saLengthInput) {
        this.saLengthInput = saLengthInput;
    }

    /** ASH grey cell. */
    public String getAshOutput() {
        return ashOutput;
    }

    /** Sets ASH grey cell. */
    public void setAshOutput(String ashOutput) {
        this.ashOutput = ashOutput;
    }

    /** ASH drop-down. OnOff: OFF or ON. */
    public String getAshInput() {
        return ashInput;
    }

    /** Sets ASH white cell. */
    public void setAshInput(String ashInput) {
        this.ashInput = ashInput;
    }

    /** UDL grey cell. */
    public String getUdlOutput() {
        return udlOutput;
    }

    /** Sets UDL grey cell. */
    public void setUdlOutput(String udlOutput) {
        this.udlOutput = udlOutput;
    }

    /** UDL white cell. */
    public String getUdlInput() {
        return udlInput;
    }

    /** Sets UDL white cell. */
    public void setUdlInput(String udlInput) {
        this.udlInput = udlInput;
    }

    /** LDL grey cell. */
    public String getLdlOutput() {
        return ldlOutput;
    }

    /** Sets LDL grey cell. */
    public void setLdlOutput(String ldlOutput) {
        this.ldlOutput = ldlOutput;
    }

    /** LDL white cell. */
    public String getLdlInput() {
        return ldlInput;
    }

    /** Sets LDL white cell. */
    public void setLdlInput(String ldlInput) {
        this.ldlInput = ldlInput;
    }

    /** ACHM grey cell. */
    public String getAchmOutput() {
        return achmOutput;
    }

    /** Sets ACHM grey cell. */
    public void setAchmOutput(String achmOutput) {
        this.achmOutput = achmOutput;
    }

    /** ACHM selected row. */
    public String getAchmInput() {
        return achmInput;
    }

    /** Sets ACHM selected row. */
    public void setAchmInput(String achmInput) {
        this.achmInput = achmInput;
    }

    /** Acoustic Mode grey cell. */
    public String getAcousticModeOutput() {
        return acousticModeOutput;
    }

    /** Sets Acoustic Mode grey cell. */
    public void setAcousticModeOutput(String acousticModeOutput) {
        this.acousticModeOutput = acousticModeOutput;
    }

    /** Acoustic Mode selected row. */
    public String getAcousticModeInput() {
        return acousticModeInput;
    }

    /** Sets Acoustic Mode selected row. */
    public void setAcousticModeInput(String acousticModeInput) {
        this.acousticModeInput = acousticModeInput;
    }

    /** Attack Mode grey cell. */
    public String getAttackModeOutput() {
        return attackModeOutput;
    }

    /** Sets Attack Mode grey cell. */
    public void setAttackModeOutput(String attackModeOutput) {
        this.attackModeOutput = attackModeOutput;
    }

    /** Attack Mode selected row. */
    public String getAttackModeInput() {
        return attackModeInput;
    }

    /** Sets Attack Mode selected row. */
    public void setAttackModeInput(String attackModeInput) {
        this.attackModeInput = attackModeInput;
    }

    /** Wake Sens grey cell. */
    public String getWakeSensOutput() {
        return wakeSensOutput;
    }

    /** Sets Wake Sens grey cell. */
    public void setWakeSensOutput(String wakeSensOutput) {
        this.wakeSensOutput = wakeSensOutput;
    }

    /** Wake Sens selected row. */
    public String getWakeSensInput() {
        return wakeSensInput;
    }

    /** Sets Wake Sens selected row. */
    public void setWakeSensInput(String wakeSensInput) {
        this.wakeSensInput = wakeSensInput;
    }

    /** Fuse grey cell. */
    public String getFuseOutput() {
        return fuseOutput;
    }

    /** Sets Fuse grey cell. */
    public void setFuseOutput(String fuseOutput) {
        this.fuseOutput = fuseOutput;
    }

    /** Fuse selected row. */
    public String getFuseInput() {
        return fuseInput;
    }

    /** Sets Fuse selected row. */
    public void setFuseInput(String fuseInput) {
        this.fuseInput = fuseInput;
    }

    /** Home Enab grey cell. */
    public String getHomeEnabOutput() {
        return homeEnabOutput;
    }

    /** Sets Home Enab grey cell. */
    public void setHomeEnabOutput(String homeEnabOutput) {
        this.homeEnabOutput = homeEnabOutput;
    }

    /** Home Enab selected row. */
    public String getHomeEnabInput() {
        return homeEnabInput;
    }

    /** Sets Home Enab selected row. */
    public void setHomeEnabInput(String homeEnabInput) {
        this.homeEnabInput = homeEnabInput;
    }

    /** Int Guide Mode grey cell. */
    public String getIntGuideModeOutput() {
        return intGuideModeOutput;
    }

    /** Sets Int Guide Mode grey cell. */
    public void setIntGuideModeOutput(String intGuideModeOutput) {
        this.intGuideModeOutput = intGuideModeOutput;
    }

    /** Int Guide Mode selected row. */
    public String getIntGuideModeInput() {
        return intGuideModeInput;
    }

    /** Sets Int Guide Mode selected row. */
    public void setIntGuideModeInput(String intGuideModeInput) {
        this.intGuideModeInput = intGuideModeInput;
    }

    /** Torpedo Stop grey cell. */
    public String getTorpedoStopOutput() {
        return torpedoStopOutput;
    }

    /** Sets Torpedo Stop grey cell. */
    public void setTorpedoStopOutput(String torpedoStopOutput) {
        this.torpedoStopOutput = torpedoStopOutput;
    }

    /** Torpedo Stop selected row. */
    public String getTorpedoStopInput() {
        return torpedoStopInput;
    }

    /** Sets Torpedo Stop selected row. */
    public void setTorpedoStopInput(String torpedoStopInput) {
        this.torpedoStopInput = torpedoStopInput;
    }

    /** Homing Contact grey cell. */
    public String getHomingContactOutput() {
        return homingContactOutput;
    }

    /** Sets Homing Contact grey cell. */
    public void setHomingContactOutput(String homingContactOutput) {
        this.homingContactOutput = homingContactOutput;
    }

    /** Battery Voltage grey cell. */
    public String getBatteryVoltageOutput() {
        return batteryVoltageOutput;
    }

    /** Sets Battery Voltage grey cell. */
    public void setBatteryVoltageOutput(String batteryVoltageOutput) {
        this.batteryVoltageOutput = batteryVoltageOutput;
    }

    /** Motor Current grey cell. */
    public String getMotorCurrentOutput() {
        return motorCurrentOutput;
    }

    /** Sets Motor Current grey cell. */
    public void setMotorCurrentOutput(String motorCurrentOutput) {
        this.motorCurrentOutput = motorCurrentOutput;
    }

    /** Motor Current grey cell. Not filled from the other system. */
    public String getMotorCurrentInput() {
        return motorCurrentInput;
    }

    /** Sets Motor Current white cell. */
    public void setMotorCurrentInput(String motorCurrentInput) {
        this.motorCurrentInput = motorCurrentInput;
    }

    /** FOC Recap grey cell. */
    public String getFocRecapOutput() {
        return focRecapOutput;
    }

    /** Sets FOC Recap grey cell. */
    public void setFocRecapOutput(String focRecapOutput) {
        this.focRecapOutput = focRecapOutput;
    }

    /** FOC Recap grey cell. Not filled from the other system. */
    public String getFocRecapInput() {
        return focRecapInput;
    }

    /** Sets FOC Recap white cell. */
    public void setFocRecapInput(String focRecapInput) {
        this.focRecapInput = focRecapInput;
    }

    /** Bin Pressure grey cell. */
    public String getBinPressureOutput() {
        return binPressureOutput;
    }

    /** Sets Bin Pressure grey cell. */
    public void setBinPressureOutput(String binPressureOutput) {
        this.binPressureOutput = binPressureOutput;
    }

    /** Bin Pressure grey cell. Not filled from the other system. */
    public String getBinPressureInput() {
        return binPressureInput;
    }

    /** Sets Bin Pressure white cell. */
    public void setBinPressureInput(String binPressureInput) {
        this.binPressureInput = binPressureInput;
    }

    /** ACCHM Echo grey cell. */
    public String getAcchmEchoOutput() {
        return acchmEchoOutput;
    }

    /** Sets ACCHM Echo grey cell. */
    public void setAcchmEchoOutput(String acchmEchoOutput) {
        this.acchmEchoOutput = acchmEchoOutput;
    }

    /** ACCHM Echo grey cell. Not filled from the other system. */
    public String getAcchmEchoInput() {
        return acchmEchoInput;
    }

    /** Sets ACCHM Echo white cell. */
    public void setAcchmEchoInput(String acchmEchoInput) {
        this.acchmEchoInput = acchmEchoInput;
    }
}
