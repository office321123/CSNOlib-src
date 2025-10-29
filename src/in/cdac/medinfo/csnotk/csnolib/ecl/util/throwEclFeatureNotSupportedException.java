package in.cdac.medinfo.csnotk.csnolib.ecl.util;

public class throwEclFeatureNotSupportedException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public throwEclFeatureNotSupportedException(String message) {
		super(String.format("The '%s' ECL feature is not supported by this implementation.", message));
	}
}
