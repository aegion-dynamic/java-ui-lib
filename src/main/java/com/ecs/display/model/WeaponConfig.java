package com.ecs.display.model;

/**
 * One weapon configuration.
 * The config name is a char array.
 * Speeds and depth are doubles. Distances and sonar are floats.
 * Those numbers become Speed, Depth, or Distance only through the to-methods,
 * which attach the unit.
 * ASH and Wake Guidance are OnOff. No Swing types.
 */
public class WeaponConfig {

    private WeaponConfigState weapon;
    private char[] configName = new char[0];
    private Double initialSpeed;
    private Double orderedSpeed;
    private Double orderedDepth;
    private Double searchSpeed;
    private Float enbDist;
    private Float udl;
    private Float ldl;
    private OnOff ash;
    private Float maxRd;
    private AcousticHeadMode acousticHeadMode;
    private Float attackSonarRange;
    private TargetType attackMode;
    private OnOff wakeGuidance;
    private GuidanceMode guidanceMode;
    private InternalGuidanceMode homingMode;
    private String comments = "";

    /** Returns the weapon. */
    public WeaponConfigState getWeapon() {
        return weapon;
    }

    /** Sets the weapon. */
    public void setWeapon(WeaponConfigState weapon) {
        this.weapon = weapon;
    }

    /** Returns the config name. */
    public char[] getConfigName() {
        char[] copy = new char[configName.length];
        System.arraycopy(configName, 0, copy, 0, configName.length);
        return copy;
    }

    /** Sets the config name. */
    public void setConfigName(char[] configName) {
        if (configName == null) {
            this.configName = new char[0];
            return;
        }
        this.configName = new char[configName.length];
        System.arraycopy(configName, 0, this.configName, 0, configName.length);
    }

    /** The config name as text, for a drop-down or a label. */
    public String configNameText() {
        return new String(configName);
    }

    /** Initial Speed in knots, or null when the box was left empty. */
    public Double getInitialSpeed() {
        return initialSpeed;
    }

    /** Sets the initial speed. */
    public void setInitialSpeed(Double initialSpeed) {
        this.initialSpeed = initialSpeed;
    }

    /** This value wrapped in the sample initial speed type. */
    public Speed toInitialSpeed() {
        return initialSpeed == null ? null : new Speed(initialSpeed.doubleValue());
    }

    /** Ordered Speed in knots. */
    public Double getOrderedSpeed() {
        return orderedSpeed;
    }

    /** Sets the ordered speed. */
    public void setOrderedSpeed(Double orderedSpeed) {
        this.orderedSpeed = orderedSpeed;
    }

    /** This value wrapped in the sample ordered speed type. */
    public Speed toOrderedSpeed() {
        return orderedSpeed == null ? null : new Speed(orderedSpeed.doubleValue());
    }

    /** Ordered Depth in metres. */
    public Double getOrderedDepth() {
        return orderedDepth;
    }

    /** Sets the ordered depth. */
    public void setOrderedDepth(Double orderedDepth) {
        this.orderedDepth = orderedDepth;
    }

    /** This value wrapped in the sample ordered depth type. */
    public Depth toOrderedDepth() {
        return orderedDepth == null ? null : new Depth(orderedDepth.doubleValue());
    }

    /** Search Speed in knots. The form label is Search Speed. */
    public Double getSearchSpeed() {
        return searchSpeed;
    }

    /** Sets the search speed. */
    public void setSearchSpeed(Double searchSpeed) {
        this.searchSpeed = searchSpeed;
    }

    /** This value wrapped in the sample search speed type. */
    public Speed toSearchSpeed() {
        return searchSpeed == null ? null : new Speed(searchSpeed.doubleValue());
    }

    /** Enb Dist in metres. */
    public Float getEnbDist() {
        return enbDist;
    }

    /** Sets the enb dist. */
    public void setEnbDist(Float enbDist) {
        this.enbDist = enbDist;
    }

    /** This value wrapped in the sample enb dist type. */
    public Distance toEnbDist() {
        return enbDist == null ? null : new Distance(enbDist.floatValue());
    }

    /** Returns the udl. */
    public Float getUdl() {
        return udl;
    }

    /** Sets the udl. */
    public void setUdl(Float udl) {
        this.udl = udl;
    }

    /** This value wrapped in the sample udl type. */
    public Distance toUdl() {
        return udl == null ? null : new Distance(udl.floatValue());
    }

    /** Returns the ldl. */
    public Float getLdl() {
        return ldl;
    }

    /** Sets the ldl. */
    public void setLdl(Float ldl) {
        this.ldl = ldl;
    }

    /** This value wrapped in the sample ldl type. */
    public Distance toLdl() {
        return ldl == null ? null : new Distance(ldl.floatValue());
    }

    /** Returns the ash. */
    public OnOff getAsh() {
        return ash;
    }

    /** Sets the ash. */
    public void setAsh(OnOff ash) {
        this.ash = ash;
    }

    /** Max RD in metres. */
    public Float getMaxRd() {
        return maxRd;
    }

    /** Sets the max rd. */
    public void setMaxRd(Float maxRd) {
        this.maxRd = maxRd;
    }

    /** This value wrapped in the sample max rd type. */
    public Distance toMaxRd() {
        return maxRd == null ? null : new Distance(maxRd.floatValue());
    }

    /** Returns the acoustic head mode. */
    public AcousticHeadMode getAcousticHeadMode() {
        return acousticHeadMode;
    }

    /** Sets the acoustic head mode. */
    public void setAcousticHeadMode(AcousticHeadMode acousticHeadMode) {
        this.acousticHeadMode = acousticHeadMode;
    }

    /** Sonar range in metres. The one sonar range, on Attack Parameters. */
    public Float getAttackSonarRange() {
        return attackSonarRange;
    }

    /** Sets the attack sonar range. */
    public void setAttackSonarRange(Float attackSonarRange) {
        this.attackSonarRange = attackSonarRange;
    }

    /** This value wrapped in the sample sonar range type. */
    public Distance toSonarRange() {
        return attackSonarRange == null ? null : new Distance(attackSonarRange.floatValue());
    }

    /** Returns the attack mode. */
    public TargetType getAttackMode() {
        return attackMode;
    }

    /** Sets the attack mode. */
    public void setAttackMode(TargetType attackMode) {
        this.attackMode = attackMode;
    }

    /** Returns the wake guidance. */
    public OnOff getWakeGuidance() {
        return wakeGuidance;
    }

    /** Sets the wake guidance. */
    public void setWakeGuidance(OnOff wakeGuidance) {
        this.wakeGuidance = wakeGuidance;
    }

    /** Returns the guidance mode. */
    public GuidanceMode getGuidanceMode() {
        return guidanceMode;
    }

    /** Sets the guidance mode. */
    public void setGuidanceMode(GuidanceMode guidanceMode) {
        this.guidanceMode = guidanceMode;
    }

    /** Returns the homing mode. */
    public InternalGuidanceMode getHomingMode() {
        return homingMode;
    }

    /** Sets the homing mode. */
    public void setHomingMode(InternalGuidanceMode homingMode) {
        this.homingMode = homingMode;
    }

    /** Returns the comments. */
    public String getComments() {
        return comments;
    }

    /** Sets the comments. */
    public void setComments(String comments) {
        this.comments = comments == null ? "" : comments;
    }
}
