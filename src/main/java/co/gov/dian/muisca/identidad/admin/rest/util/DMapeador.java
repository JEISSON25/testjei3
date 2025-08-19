package co.gov.dian.muisca.identidad.admin.rest.util;

import java.text.ParseException;

import co.gov.dian.muisca.arquitectura.util.DFechaUtils;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesAttTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DRegistroappAttTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DRegistroappPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DRegistroappTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DTercerosAplicacionAttTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DTercerosAplicacionPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DTercerosAplicacionTO;

import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DAplicacion;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DAplicacionTercero;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DRegistroAplicacion;

public class DMapeador {

	public static DAplicacionesTO mapearRegToApp(DRegistroAplicacion regAplicacion) throws ParseException {
		DAplicacionesPKTO pk = new DAplicacionesPKTO();
		pk.setIdeAplicacion(regAplicacion.getIdApp());

		DAplicacionesAttTO att = new DAplicacionesAttTO();
		att.setCodEstado(regAplicacion.getEstado());
		att.setFecDesde(new Long(DFechaUtils.getFechaNegocio(regAplicacion.getFechaDesde(), "yyyy-MM-dd")));
		att.setFecHasta(new Long(DFechaUtils.getFechaNegocio(regAplicacion.getFechaHasta(), "yyyy-MM-dd")));
		att.setNomAplicacion(regAplicacion.getNombreApp());

		return new DAplicacionesTO(pk, att);
	}

	public static DTercerosAplicacionTO mapearRegToTercero(DRegistroAplicacion regAplicacion) throws ParseException {
		DTercerosAplicacionPKTO pk = new DTercerosAplicacionPKTO();
		pk.setFecDesde(new Long(DFechaUtils.getFechaNegocio(regAplicacion.getFechaDesde(), "yyyy-MM-dd")));
		pk.setFecHasta(new Long(DFechaUtils.getFechaNegocio(regAplicacion.getFechaHasta(), "yyyy-MM-dd")));
		pk.setIdeAplicacion(regAplicacion.getIdApp());

		DTercerosAplicacionAttTO att = new DTercerosAplicacionAttTO();
		att.setCodEstado(regAplicacion.getEstado());

		return new DTercerosAplicacionTO(pk, att);
	}

	public static DRegistroAplicacion mapearRegToReg(DRegistroappTO to) {
		DRegistroAplicacion regAplicacion = new DRegistroAplicacion();
		regAplicacion.setClientID(to.getPK().getClientId());
		regAplicacion.setClientSecret(to.getAtt().getClientSecret());
		regAplicacion.setDescripcionApp(to.getAtt().getDescripcion());
		regAplicacion.setDireccionIP(to.getAtt().getIp());
		regAplicacion.setEstado(to.getAtt().getEstado());
		regAplicacion.setFechaDesde(obtenerFecha(new Long(DFechaUtils.getFechaNegocio(to.getAtt().getFecDesde()))));
		regAplicacion.setFechaHasta(obtenerFecha(new Long(DFechaUtils.getFechaNegocio(to.getAtt().getFecHasta()))));
		regAplicacion.setIdApp(to.getAtt().getIdeAplicacion());
		regAplicacion.setLlaveEncripcion(to.getAtt().getEncriptionKey());
		regAplicacion.setLlavePublicaDIAN(to.getAtt().getPublicKeyDian());
		regAplicacion.setLlavePublicaTercero(to.getAtt().getPublicKeyOrg());
		regAplicacion.setUrlCallBack(to.getAtt().getCallback());
		regAplicacion.setUsuarioSistema(to.getAtt().getCodigoUsuario());
		return regAplicacion;
	}

	public static DRegistroappTO mapearRegToReg(DRegistroAplicacion regAplicacion) throws ParseException {
		DRegistroappPKTO pk = new DRegistroappPKTO();
		pk.setClientId(regAplicacion.getClientID());

		DRegistroappAttTO att = new DRegistroappAttTO();
		att.setCallback(regAplicacion.getUrlCallBack());
		att.setClientSecret(regAplicacion.getClientSecret());
		att.setCodigoUsuario(regAplicacion.getUsuarioSistema());
		att.setDescripcion(regAplicacion.getDescripcionApp());
		att.setEncriptionKey(regAplicacion.getLlaveEncripcion());
		att.setEstado(regAplicacion.getEstado());
		att.setIp(regAplicacion.getDireccionIP());
		att.setNitOrganizacion(regAplicacion.getNitTercero());
		att.setNombre(regAplicacion.getNombreApp());
		att.setPublicKeyDian(regAplicacion.getLlavePublicaDIAN());
		att.setPublicKeyOrg(regAplicacion.getLlavePublicaTercero());
		att.setValEncrKeyHab(regAplicacion.getAccesoEncriptado());
		return new DRegistroappTO(pk, att);
	}

	public static DTercerosAplicacionTO mapear(DAplicacionTercero tercero) throws ParseException {
		DTercerosAplicacionPKTO pk = new DTercerosAplicacionPKTO();
		pk.setFecDesde(new Long(DFechaUtils.getFechaNegocio(tercero.getFechaDesde(), "yyyy-MM-dd")));
		pk.setFecHasta(new Long(DFechaUtils.getFechaNegocio(tercero.getFechaHasta(), "yyyy-MM-dd")));
		pk.setIdeAplicacion(tercero.getIdApp());
		DTercerosAplicacionAttTO att = new DTercerosAplicacionAttTO();
		att.setCodEstado(tercero.getEstado());

		return new DTercerosAplicacionTO(pk, att);
	}

	public static DAplicacionesTO mapear(DAplicacion aplicacion) throws ParseException {
		DAplicacionesPKTO pk = new DAplicacionesPKTO();
		pk.setIdeAplicacion(aplicacion.getIdApp());

		DAplicacionesAttTO att = new DAplicacionesAttTO();
		att.setCodEstado(aplicacion.getEstado());
		att.setFecDesde(new Long(DFechaUtils.getFechaNegocio(aplicacion.getFechaDesde(), "yyyy-MM-dd")));
		att.setFecHasta(new Long(DFechaUtils.getFechaNegocio(aplicacion.getFechaHasta(), "yyyy-MM-dd")));
		att.setIdeTipoAplicacion(aplicacion.getTipoApp());
		att.setNomAplicacion(aplicacion.getNombreApp());
		att.setValRoles(aplicacion.getRolesApp());

		return new DAplicacionesTO(pk, att);
	}

	public static DAplicacion mapear(DAplicacionesTO aplicacion) {
		if (aplicacion == null) {
			return null;
		}

		DAplicacion app = new DAplicacion();

		if (aplicacion.getPK() != null) {
			app.setIdApp(aplicacion.getPK().getIdeAplicacion());
		}

		if (aplicacion.getAtt() != null) {
			DAplicacionesAttTO att = aplicacion.getAtt();
			app.setEstado(att.getCodEstado());
			app.setFechaDesde(obtenerFecha(att.getFecDesde()));
			app.setFechaHasta(obtenerFecha(att.getFecHasta()));
			app.setNombreApp(att.getNomAplicacion());
			app.setRolesApp(att.getValRoles());
			app.setTipoApp(att.getIdeTipoAplicacion());
		}

		return app;
	}

	public static DAplicacionTercero mapear(DTercerosAplicacionTO tercero) {
		DAplicacionTercero aplicacionTercero = new DAplicacionTercero();

		aplicacionTercero.setIdApp(tercero.getPK().getIdeAplicacion());
		aplicacionTercero.setEstado(tercero.getAtt().getCodEstado());
		aplicacionTercero.setFechaDesde(obtenerFecha(tercero.getPK().getFecDesde()));
		aplicacionTercero.setFechaHasta(obtenerFecha(tercero.getPK().getFecHasta()));
		return aplicacionTercero;
	}

	private static String obtenerFecha(Long fecha) {
		if (fecha == null) {
			return null;
		}

		String fechaStr = String.valueOf(fecha);
		String anio = fechaStr.substring(0, 4);
		String mes = fechaStr.substring(4, 6);
		String dia = fechaStr.substring(6, 8);

		return anio + "-" + mes + "-" + dia;
	}
}
