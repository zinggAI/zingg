package zingg.common.core.documenter.model;

/**
 * One record of a training pair, with the same columns as the marked and
 * unmarked training data that the labeller writes. Two records with the same
 * z_cluster make one pair. The field columns match DocumenterTestArguments.
 *
 * Field order sets the column order of the dataframe. The model template
 * shows columns from index 3, so keep the z_ columns first.
 */
public class DocumenterPairRecord {
    public final String z_cluster;
    public final Long z_zid;
    public final Double z_prediction;
    public final Double z_score;
    public final Integer z_isMatch;
    public final String z_zsource;
    public final String recId;
    public final String fname;
    public final String lname;
    public final String stNo;
    public final String add1;
    public final String add2;
    public final String city;
    public final String areacode;
    public final String state;
    public final String dob;
    public final String ssn;

    public DocumenterPairRecord(String z_cluster, Long z_zid, Double z_prediction, Double z_score,
            Integer z_isMatch, String z_zsource, String recId, String fname, String lname, String stNo,
            String add1, String add2, String city, String areacode, String state, String dob, String ssn) {
        this.z_cluster = z_cluster;
        this.z_zid = z_zid;
        this.z_prediction = z_prediction;
        this.z_score = z_score;
        this.z_isMatch = z_isMatch;
        this.z_zsource = z_zsource;
        this.recId = recId;
        this.fname = fname;
        this.lname = lname;
        this.stNo = stNo;
        this.add1 = add1;
        this.add2 = add2;
        this.city = city;
        this.areacode = areacode;
        this.state = state;
        this.dob = dob;
        this.ssn = ssn;
    }
}
