package com.ecs.display.model;

/**
 * One tube on Torpedo Trajectory.
 * Grey cells are the output. White cells are the input.
 * Each value is the text in that box. A number is still text here.
 * Use {@link Convert} to turn it into a float or back.
 */
public class Trajectory {

    private String rt = "";
    private String maxRt = "";
    private String wtb = "";
    private String tthb = "";
    private String ttvb = "";
    private String wr = "";
    private String apfDtn = "";
    private String achm = "";
    private String ndb = "";
    private String lat = "";
    private String lon = "";
    private String ttr = "";
    private String wtr = "";
    private String wCoOutput = "";
    private String wSpOutput = "";
    private String wDpOutput = "";
    private String wCo = "";
    private String wSp = "";
    private String wDp = "";
    private String tgtId = "";

    /** RT. Grey output. */
    public String getRt() {
        return rt;
    }

    /** Sets RT. */
    public void setRt(String rt) {
        this.rt = rt;
    }

    /** Max RT. White input. */
    public String getMaxRt() {
        return maxRt;
    }

    /** Sets Max RT. */
    public void setMaxRt(String maxRt) {
        this.maxRt = maxRt;
    }

    /** WTB. Grey output. */
    public String getWtb() {
        return wtb;
    }

    /** Sets WTB. */
    public void setWtb(String wtb) {
        this.wtb = wtb;
    }

    /** TTHB. Grey output. */
    public String getTthb() {
        return tthb;
    }

    /** Sets TTHB. */
    public void setTthb(String tthb) {
        this.tthb = tthb;
    }

    /** TTVB. White input. */
    public String getTtvb() {
        return ttvb;
    }

    /** Sets TTVB. */
    public void setTtvb(String ttvb) {
        this.ttvb = ttvb;
    }

    /** WR. Grey output. */
    public String getWr() {
        return wr;
    }

    /** Sets WR. */
    public void setWr(String wr) {
        this.wr = wr;
    }

    /** ApfDtn. White input. */
    public String getApfDtn() {
        return apfDtn;
    }

    /** Sets ApfDtn. */
    public void setApfDtn(String apfDtn) {
        this.apfDtn = apfDtn;
    }

    /** Achm. Grey output. */
    public String getAchm() {
        return achm;
    }

    /** Sets Achm. */
    public void setAchm(String achm) {
        this.achm = achm;
    }

    /** NDB. Grey output. */
    public String getNdb() {
        return ndb;
    }

    /** Sets NDB. */
    public void setNdb(String ndb) {
        this.ndb = ndb;
    }

    /** Lat. Grey output. */
    public String getLat() {
        return lat;
    }

    /** Sets Lat. */
    public void setLat(String lat) {
        this.lat = lat;
    }

    /** Lon. White input. */
    public String getLon() {
        return lon;
    }

    /** Sets Lon. */
    public void setLon(String lon) {
        this.lon = lon;
    }

    /** TTR. Grey output. */
    public String getTtr() {
        return ttr;
    }

    /** Sets TTR. */
    public void setTtr(String ttr) {
        this.ttr = ttr;
    }

    /** WTR. White input. */
    public String getWtr() {
        return wtr;
    }

    /** Sets WTR. */
    public void setWtr(String wtr) {
        this.wtr = wtr;
    }

    /** WCo. Grey output. */
    public String getWCoOutput() {
        return wCoOutput;
    }

    /** Sets WCo output. */
    public void setWCoOutput(String wCoOutput) {
        this.wCoOutput = wCoOutput;
    }

    /** WSp. Grey output. */
    public String getWSpOutput() {
        return wSpOutput;
    }

    /** Sets WSp output. */
    public void setWSpOutput(String wSpOutput) {
        this.wSpOutput = wSpOutput;
    }

    /** WDp. Grey output. */
    public String getWDpOutput() {
        return wDpOutput;
    }

    /** Sets WDp output. */
    public void setWDpOutput(String wDpOutput) {
        this.wDpOutput = wDpOutput;
    }

    /** WCo. White input. */
    public String getWCo() {
        return wCo;
    }

    /** Sets WCo. */
    public void setWCo(String wCo) {
        this.wCo = wCo;
    }

    /** WSp. White input. */
    public String getWSp() {
        return wSp;
    }

    /** Sets WSp. */
    public void setWSp(String wSp) {
        this.wSp = wSp;
    }

    /** WDp. White input. */
    public String getWDp() {
        return wDp;
    }

    /** Sets WDp. */
    public void setWDp(String wDp) {
        this.wDp = wDp;
    }

    /** TGT ID. The selected row. */
    public String getTgtId() {
        return tgtId;
    }

    /** Sets TGT ID. */
    public void setTgtId(String tgtId) {
        this.tgtId = tgtId;
    }
}
