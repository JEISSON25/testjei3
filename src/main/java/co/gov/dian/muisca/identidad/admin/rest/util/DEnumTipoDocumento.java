package co.gov.dian.muisca.identidad.admin.rest.util;

public enum DEnumTipoDocumento {

	RC(11, 10910092, "Registro civil de nacimiento"), 
	TI(12, 10910093, "Tarjeta de identidad"), 
	CC(13, 10910094, "Cédula de ciudadanía"), 
	REGNOID(14, 10910036, "Certificado Registraduría sin Identificación"), 
	TE(21, 10910095, "Tarjeta de extranjería"), 
	CE(22, 10910096, "Cédula de extranjería"), 
	NIT(31, 10910097, "Número de Identificación Tributaria"), 
	CR(34, 10910417, "Certificado de registraduria sin identificacion"), 
	PS(41, 10910098, "Pasaporte"), 
	EXT(42,10910394, "Documento de identificación extranjero"), 
	DIE(44, 10923031,"Documento de identificación para extranjeros que corresponde a Persona Jurídica"), 
	CD(46, 10930953, "Carnet diplomatico"), 
	US(90, 10910035, "Usuario Sistema"), 
	EXJ(44, 10923031, "Documento de Identificación Extranjeros Persona Jurídica"), 
	PEP(47, 10930954, "Permiso Especial de Permanencia PEP"), 
	PPT(48, 10930955, "Permiso por Protección Temporal PPT"), 
	DEFDIAN(43, 10922973, "Sin Identificación del Exterior o para Uso Definido DIAN");
	
	public int codExterno;
	public int codInterno;
	public String nombre;

	private DEnumTipoDocumento(int codExterno, int codInterno, String nombre) {
		this.codExterno = codExterno;
		this.codInterno = codInterno;
		this.nombre = nombre;
	}

	public String toString() {
		return this.name() + "= " + this.codInterno + ", " + this.codExterno + ", " + this.nombre;
	}

	public static DEnumTipoDocumento getEnumTipoDocumento(String tipoDocumento) {

		switch (tipoDocumento) {
		case "RC":			return DEnumTipoDocumento.RC;
		case "REGNOID":			return DEnumTipoDocumento.REGNOID;
		case "TI":			return DEnumTipoDocumento.TI;
		case "CC":			return DEnumTipoDocumento.CC;
		case "TE":			return DEnumTipoDocumento.TE;
		case "CE":			return DEnumTipoDocumento.CE;
		case "NI":			return DEnumTipoDocumento.NIT;
		case "CR":			return DEnumTipoDocumento.CR;
		case "PS":			return DEnumTipoDocumento.PS;
		case "EX":			return DEnumTipoDocumento.EXT;
		case "DI":			return DEnumTipoDocumento.DIE;
		case "CD":			return DEnumTipoDocumento.CD;
		case "US":			return DEnumTipoDocumento.US;
		case "EXJ":			return DEnumTipoDocumento.EXJ;
		case "PEP":			return DEnumTipoDocumento.PEP;
		case "PPT":			return DEnumTipoDocumento.PPT;
		case "DEFDIAN":			return DEnumTipoDocumento.DEFDIAN;
		default:
			return null;
		}

	}
	
	public static String getNombrePorCodigoInterno(int codigoInterno) {
	    for (DEnumTipoDocumento tipo : DEnumTipoDocumento.values()) {
	        if (tipo.codInterno == codigoInterno) {
	            return tipo.nombre;
	        }
	    }
	    return null;
	}

}
