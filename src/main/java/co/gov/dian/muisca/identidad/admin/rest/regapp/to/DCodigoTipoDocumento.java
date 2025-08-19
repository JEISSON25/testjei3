package co.gov.dian.muisca.identidad.admin.rest.regapp.to;

public enum DCodigoTipoDocumento {
	CC(13), TI(12), CE(22), PS(41), US(90), RC(11), REGNOID(14), TE(21), EXT(42), CD(46), NIT(31), DEFDIAN(43), EXJ(44), PEP(47), PPT(48);

	private Integer codTipoDoc;

	private DCodigoTipoDocumento(Integer codTipoDoc) {
		this.codTipoDoc = codTipoDoc;
	}

	public Integer getCodTipoDoc() {
		return this.codTipoDoc;
	}

	public static DCodigoTipoDocumento getEnum(final Integer cod) {
		switch (cod) {
		case 13:
			return CC;
		case 12:
			return TI;
		case 22:
			return CE;
		case 41:
			return PS;
		case 90:
			return US;
		case 11:
			return RC;
		case 14:
			return REGNOID;
		case 21:
			return TE;
		case 42:
			return EXT;
		case 46:
			return CD;
		case 31:
			return NIT;
		case 43:
			return DEFDIAN;
		case 44:
			return EXJ;
		case 47:
			return PEP;
		case 48:
			return PPT;

		default:
			throw new IllegalArgumentException("Código inválido" + cod);
		}
	}

}
