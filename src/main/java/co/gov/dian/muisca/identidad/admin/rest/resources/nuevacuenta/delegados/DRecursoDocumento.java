package co.gov.dian.muisca.identidad.admin.rest.resources.nuevacuenta.delegados;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.util.Date;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.TreeMap;

import org.apache.log4j.Logger;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.formateador.implgenerica.DFechaHora;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.web.IDConstantesWeb;
import co.gov.dian.muisca.entradasalida.acciones.DCmdAccConsDocumentoES;
import co.gov.dian.muisca.entradasalida.acciones.DCmdAccConsFormato;
import co.gov.dian.muisca.entradasalida.acciones.DCmdAccConsIdentificadorDoc;
import co.gov.dian.muisca.entradasalida.acciones.documentos.DCmdAccFormalizarDocumento;
import co.gov.dian.muisca.entradasalida.constantes.DTipoEntrada;
import co.gov.dian.muisca.entradasalida.documento.DDocumentoUtil;
import co.gov.dian.muisca.entradasalida.documento.DIdentificadorDoc;
import co.gov.dian.muisca.entradasalida.documento.IDCasilla;
import co.gov.dian.muisca.entradasalida.documento.IDCasillaColumnaDoc;
import co.gov.dian.muisca.entradasalida.documento.IDDocumento;
import co.gov.dian.muisca.entradasalida.documento.IDGrupoDoc;
import co.gov.dian.muisca.entradasalida.documento.IDOcurrencia;
import co.gov.dian.muisca.entradasalida.documento.impl.DDocumentoFactory;
import co.gov.dian.muisca.entradasalida.formatos.IDCasillaColumnaFto;
import co.gov.dian.muisca.entradasalida.formatos.IDCasillaFormato;
import co.gov.dian.muisca.entradasalida.formatos.IDFormato;
import co.gov.dian.muisca.entradasalida.formatos.IDGrupoFormato;
import co.gov.dian.muisca.entradasalida.general.to.formato.DCasillaNegocioPKTO;
import co.gov.dian.muisca.entradasalida.general.to.formato.DCasillaPKTO;
import co.gov.dian.muisca.entradasalida.pdf.DNubePuntosTO;
import co.gov.dian.muisca.entradasalida.pdf.DParserNubePuntos;
import co.gov.dian.muisca.entradasalida.pdf.seguridad.md5.GeneradorMd5;
import co.gov.dian.muisca.general.tipos.DParametro;

public abstract class DRecursoDocumento extends DRecurso{


	   private static Logger logger = Logger.getLogger(DRecursoDocumento.class);
	   
	   private static final int LONGITUD_FECHA=8;   
		 

	   protected static final String PREFIJO_SET = "set";
	   protected static final String PREFIJO_GET = "get";
	   protected static final String PREFIJO_IS = "is";

	   public static final int COD_TIPO_MENSAJE = 12;
	   public static final int COD_SUBTIPO_MENSAJE = 12;

	   public static final int TIPO_CONFIG_ENTRADA_DOC = 5;

	   protected Long numeroDocumento;
	   protected String tipoDatoFH=null;

	   protected String codigoFuncionarioAutorizado;
	   protected String codigoCargoFuncionario;
	   protected Date fechaTransaccion;

	   private IDDocumento documento;
	   private IDFormato formato;

	   private Integer paginaActual;
	   private Integer numeroOcurrenciaActual;
	   private Integer totalPaginas;
	   private Integer totalOcurrenciasPagina;
	   TreeMap<Integer,
	      Collection<Object>> mapColumnas = new TreeMap<Integer, Collection<Object>>();

//	   public DRecursoDocumento(String unValorNumero) {
//	      super();
//	      try {
//	         setNumeroDocumento(unValorNumero != null ? new Long(unValorNumero): null);
//
//	      } catch (Exception unaExcepcion) {
//	         unaExcepcion.printStackTrace();
//	      }
//	   }

	   /**
	    * Permite tomar un documento y convertirlo a un Wbo que representa una
	    * pantalla especifica.
	    *
	    * @param unWboInspeccionar
	    *            Object
	    */
	   public void convertirDocumentoToWbo(Object unWboInspeccionar) {

	      if (numeroDocumento != null || documento != null) {

	         logger.debug("Inicio proceso de conversion del documento a  WBO");

	         Class unaClase = unWboInspeccionar.getClass();
	         // List unosAtributos = obtenerAtributos(unWboInspeccionar);

	         //Map casillasValor = obtenerValoresCasillaPagina();
	         Map atributosCasilla = getAtributosCasilla();
	         String nombreAtributoWBO;
	         Object unObjetoCasilla;
	         Iterator it = atributosCasilla.keySet().iterator();
	         while (it.hasNext()) {

	            // for (int i = 0; i < unosAtributos.size(); i++) {
	            nombreAtributoWBO = (String) it.next();
	            // String nombreAtributo = (String) unosAtributos.get(i);

	            // Object unObjetoCasilla =
	            // getAtributosCasilla().get(nombreAtributo);
	            unObjetoCasilla = atributosCasilla.get(nombreAtributoWBO);
	            Integer idCasilla = null;

	            IDCasillaFormato casFto = null;
	            if (unObjetoCasilla != null) {
	               if (unObjetoCasilla instanceof DCasillaPKTO) {
	                  DCasillaPKTO unaCasillaPK = (DCasillaPKTO) unObjetoCasilla;

	                  /**
	                   * Se cargan las casillas solo de esa página.
	                   */
	                  if (unaCasillaPK.getIdeGrupo().intValue() == getPaginaActual().intValue()) {
	                     idCasilla = ((DCasillaPKTO) unObjetoCasilla).getIdeCasilla();
	                  }
	               } else if (unObjetoCasilla instanceof String) {
	                  /**
	                   * Manejo casilla por medio del código concepto de
	                   * negocio
	                   */
	                  casFto = getFormato().getGrupos().getGrupo(getPaginaActual().
	                     intValue()).getCasillas().getCasilla((String) unObjetoCasilla);

	                  /**
	                   * Asegura que la casilla sea del grupo que se está
	                   * trabajando
	                   */
	                  if (casFto != null && getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                      .getCasillas().getCasilla(casFto.getId()) != null) {
	                     idCasilla = new Integer(casFto.getId());
	                  }

	               } else if (unObjetoCasilla instanceof DCasillaNegocioPKTO) {

	                  /**
	                   * Manejo casilla por medio del ide concepto de negocio
	                   */
	                  casFto = getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                           .getCasillas().getCasilla((DCasillaNegocioPKTO)unObjetoCasilla);

	                  /**
	                   * Asegura que la casilla sea del grupo que se está trabajando
	                   */
	                  if (casFto != null && getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                      .getCasillas().getCasilla(casFto.getId()) != null) {
	                     idCasilla = new Integer(casFto.getId());
	                  }
	               } else if (unObjetoCasilla instanceof int[]) {
	                  /**
	                   * La primera posición representa el concepto de negocio
	                   * y la segunda el grupo. Se debe utilizar cuando un
	                   * concepto de negocio se repite en diferentes grupos.
	                   */

	                  /**
	                   * Se verifica que la página actual sea igual al grupo
	                   * de la casilla
	                   */
	                  if (((int[]) unObjetoCasilla)[1] == getPaginaActual().intValue()) {
	                     casFto = getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                                               .getCasillas().getCasilla(new DCasillaNegocioPKTO(
	                        ((int[]) unObjetoCasilla)[0]));
	                     if (casFto != null && getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                         .getCasillas().getCasilla(casFto.getId()) != null) {
	                        idCasilla = new Integer(casFto.getId());
	                     }
	                  }
	               } else {
	                  idCasilla = (Integer) unObjetoCasilla;
	               }
	            }

	            if (idCasilla != null) {
	               //Si el formato de la casilla es nulo, se carga del formato
	               if (casFto == null){
	                  casFto = getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                           .getCasillas().getCasilla(idCasilla);
	               }

	               Object objAtributo = unWboInspeccionar;
	               try{
	                  colocarValoresWBO(nombreAtributoWBO , objAtributo, casFto);
	               }catch (Exception ex) {
	                      logger.error("Error mapeando la cadena de atributos del WBO: " + nombreAtributoWBO + " -> " +
	                                   ex.getMessage());
	               }
	           }
	         }
	         logger.debug("Fin proceso de conversion del documento a  WBO");
	      }
	   }//--convertirDocumentoToWbo()


	   private void colocarValoresWBO(String nombreAtributoWBO, Object objAtributo, IDCasillaFormato casFto)throws Exception{

	      Object valoresCasilla = null;
	      // Revisa cada atributo que se encuentre separado por '.'
	      StringTokenizer strToken = new StringTokenizer(nombreAtributoWBO, ".");
	      String unaFirmaMetodo;
	      //Object unValor = null;
	      Method unMetodo = null;
	      Class unaClase = objAtributo.getClass();
	      Class unaClaseGenerica = null;
	      String nombreAtributo;
	      String nombreAtributoLista = null;
	      Object objAtributoAnt = objAtributo;
	      Class unaClaseAnt;

	      while (strToken.hasMoreElements()) {
	         nombreAtributo = strToken.nextToken();

	         if (strToken.hasMoreElements()) {
	            if (objAtributo != null) {

	               try {
	                  // Los primeros elementos se extraen con el prefijo get
	                  unaFirmaMetodo = obtenerMetodoGet(nombreAtributo);
	                  unMetodo = unaClase.getMethod(unaFirmaMetodo, new Class[] {});
	                  objAtributo = unMetodo.invoke(objAtributo, new Object[] {});
	               } catch (NoSuchMethodException ex) {
	                  String error = "No se pudo obtener el atributo del WBO: " + nombreAtributoWBO;
	                  throw new DExcepcion(error, error);
	               }

	               if (objAtributo == null) {
	                  if (objAtributoAnt != null) {

	                     unaClase = unMetodo.getReturnType();
	                     if (unaClase.equals(List.class)) {
	                        if (nombreAtributoLista == null) {
	                           nombreAtributoLista = nombreAtributo;
	                        }

	                        if (unaClaseGenerica == null) {
	                           ParameterizedType unTipoParametrizado = (ParameterizedType) unMetodo.getGenericReturnType();
	                           unaClaseGenerica = (Class) unTipoParametrizado.getActualTypeArguments()[0];
	                        }

	                        //Se crea una instancia para la lista
	                        objAtributo = new ArrayList();
	                        unaFirmaMetodo = obtenerMetodoSet(nombreAtributoLista);
	                        unaClaseAnt = objAtributoAnt.getClass();
	                        unMetodo = unaClaseAnt.getMethod(unaFirmaMetodo, new Class[] {unaClase});
	                        unMetodo.invoke(objAtributoAnt, new Object[] {objAtributo});

	                     } else {
	                        // Si es nulo, se trata de crear una nueva instancia y hacer el set en el objeto que lo contiene
	                        objAtributo = unaClase.newInstance();
	                        unaFirmaMetodo = obtenerMetodoSet(nombreAtributo);
	                        // Se toma el objeto anterior y se hace set del nuevo objeto
	                        unaClaseAnt = objAtributoAnt.getClass();
	                        unMetodo = unaClaseAnt.getMethod(unaFirmaMetodo, new Class[] {unaClase});
	                        unMetodo.invoke(objAtributoAnt, new Object[] {objAtributo});
	                     }
	                  }
	               } else {
	                  unaClase = objAtributo.getClass();
	               }

	               //Si el objeto se trata de una lista y el atributo tiene más elementos (probablemente se trate de una lista de TOs Complejos)
	               if (objAtributo instanceof List && strToken.countTokens() >= 1)  {
	                   if (unaClaseGenerica == null){
	                       ParameterizedType unTipoParametrizado = (ParameterizedType)unMetodo.getGenericReturnType();
	                       unaClaseGenerica = (Class) unTipoParametrizado.getActualTypeArguments()[0];
	                   }
	                   String nomAtributoNuevo = "";
	                   //Se toma toda la parte faltante de la cadena de atributos
	                   while (strToken.hasMoreElements()) {
	                      nomAtributoNuevo += strToken.nextToken();
	                      if (strToken.hasMoreElements()){
	                         nomAtributoNuevo += '.';
	                      }
	                   }
	                   //Se llenan los valores de la lista en los atributos faltantes de los TOs que corresponden a la Clase de la lista
	                   llenarValoresListaTOs(nomAtributoNuevo, unaClaseGenerica, objAtributo, casFto);
	              }//--if (objAtributo instanceof List && strToken.countTokens() > 1)

	            }// if (objAtributo != null)
	         }//--  if (strToken.hasMoreElements())
	         else {
	            // Es atributo luego del último punto (.)

	            //Cuando el atributo del Wbo corresponde a una lista de TOs. Los valores se agregan a cada atributo del TO en la lista
	            if (objAtributoAnt instanceof List) {
	               llenarValoresListaTOs(nombreAtributo, unaClaseGenerica, objAtributoAnt, casFto);

	            } else {
	               //Cuando el atributo del Wbo corresponde a una lista
	               if (objAtributo instanceof List) {
	                  valoresCasilla = obtenerValoresCasillaPagina(casFto, true);
	                  if (objAtributo == null) {
	                     objAtributo = new ArrayList();
	                  }

	                  Iterator itValores = ((List) valoresCasilla).iterator();
	                  Object valor;
	                  while (itValores.hasNext()) {
	                     valor = (Object) itValores.next();
	                     ((List) valoresCasilla).add(valor);
	                  } //for()

	                  unaFirmaMetodo = obtenerMetodoSet(nombreAtributo);
	                  unMetodo = unaClase.getMethod(unaFirmaMetodo, new Class[] {unaClase});
	                  unMetodo.invoke(objAtributoAnt, new Object[] {objAtributo});

	               } else {
	                  //Solo se toma un valor de la casilla
	                  valoresCasilla = obtenerValoresCasillaPagina(casFto, false);
	                  setValorWboDeCasilla(casFto.getId(), objAtributoAnt,nombreAtributo, valoresCasilla);
	               }
	            }
	         } //else
	         //Al objeto anterior se le asigna el objeto del atributo
	         objAtributoAnt = objAtributo;
	         unaClaseAnt = objAtributoAnt.getClass();
	      } // --while

	   }


	   private String obtenerMetodoGet(String nombreAtributo) {
	      String unaFirmaMetodo;
	      unaFirmaMetodo = PREFIJO_GET + nombreAtributo.substring(0, 1).toUpperCase()
	                       + nombreAtributo.substring(1);
	      return unaFirmaMetodo;
	   }

	   private String obtenerMetodoIs(String nombreAtributo) {
	      String unaFirmaMetodo;
	      unaFirmaMetodo = PREFIJO_IS + nombreAtributo.substring(0, 1).toUpperCase()
	                       + nombreAtributo.substring(1);
	      return unaFirmaMetodo;
	   }

	   private String obtenerMetodoSet(String nombreAtributoTO) {
	      String unaFirmaMetodo;
	      unaFirmaMetodo = PREFIJO_SET + nombreAtributoTO.substring(0, 1).toUpperCase()
	                       + nombreAtributoTO.substring(1);
	      return unaFirmaMetodo;
	   }

	   /**
	    * Tipo:			Modificación
	    * Descripción:	Obtención del tipo de dato de la casilla que se está manipulando, para manejo de datos tipo FECHA-HORA
	    * Autor:		Nelson Javier Fontecha Rueda
	    * Fecha:		Julio 11 de 2011 
	    */
	   private void llenarValoresListaTOs(String nomAtributo, Class unaClase, Object objAtributo, IDCasillaFormato casFto) throws Exception {

	      //Se obtienen los valores de las casillas, indicandole al método que se trata de un atributo tipo lista
	      Object valoresCasilla = obtenerValoresCasillaPagina(casFto, true);
	      tipoDatoFH=casFto.getTipoDato();

	      //Lista del Wbo
	      List listaTos = (List) objAtributo;
	      //Lista de valores obtenida del documento
	      Iterator itValores = ((List) valoresCasilla).iterator();

	      Object valor;      

	      Object objAtributoTO;
	      for (int item = 0; itValores.hasNext(); item++) {
	         valor = (Object) itValores.next();
	         //Si el item no sobrepasa el tamaño de la lista
	         if (item < listaTos.size())
	            objAtributoTO = listaTos.get(item);
	         else
	            objAtributoTO = null; //Se deja nulo para que se cree una nueva instancia

	         //Si elemento de la lista es nulo, se crea una nueva instancia y se agrega a la lista
	         if (objAtributoTO == null) {
	            objAtributoTO = unaClase.newInstance();
	            listaTos.add(objAtributoTO);
	         } else {
	            unaClase = objAtributoTO.getClass();
	         }
	         colocarValorAtributoTO(valor, objAtributoTO, nomAtributo, unaClase);
	      } //for()
	   }

	   /**
	    * Método para colocar el valor de un atributo de un TO
	    * @param valor Object
	    * @param objAtributo Object
	    * @param nombreAtributo String
	    * @param unaClase Class
	    * @throws NoSuchMethodException
	    * @throws IllegalAccessException
	    * @throws InvocationTargetException
	    */
	   private void colocarValorAtributoTO(Object valor, Object objAtributo, String nombreAtributo, Class unaClase)
	      throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
	      Method unMetodo;
	      //Se verifica que sea un valor válido
	      if (valor != null && valor.toString().length() >0){

	         String unaFirmaMetodo;
	         StringTokenizer strToken = new StringTokenizer(nombreAtributo, ".");
	         while (strToken.hasMoreElements()) {
	            nombreAtributo = strToken.nextToken();

	            if (strToken.hasMoreElements()){
	               //Si el TO es compuesto (Ej: 'to.att.atributo')
	               unaFirmaMetodo = obtenerMetodoGet(nombreAtributo);
	               unMetodo = unaClase.getMethod(unaFirmaMetodo, new Class[] {});
	               objAtributo = unMetodo.invoke(objAtributo, new Object[] {});
	               unaClase = unMetodo.getReturnType();

	            }else{
	               //Si es el atributo final del TO.
	               //Se determina la clase del parámetro
	               Class unaClaseParametroCasilla = determinarClaseParametro(unaClase, nombreAtributo);
	               if (unaClaseParametroCasilla != null) {
	                  //Se coloca el valor en el atributo del objeto
	                  unaFirmaMetodo = obtenerMetodoSet(nombreAtributo);
	                  unMetodo = unaClase.getMethod(unaFirmaMetodo,new Class[] {unaClaseParametroCasilla});
	                  unMetodo.invoke(objAtributo,new Object[] {obtenerValor(unaClaseParametroCasilla,valor)});
	               }
	            }
	         }
	      }//--if ()
	   }
	   
	      
	   /**
	    * Tipo:			Modificación
	    * Descripción:	Adición de validación y transformación para tener en cuenta campos con datos de tipo FECHA-HORA
	    * Autor:		Nelson Javier Fontecha Rueda
	    * Fecha:		Julio 11 de 2011
	    */
	   private Object obtenerValor(Class unaClaseParametroCasilla, Object valor) {

	      if (unaClaseParametroCasilla.equals(Integer.class)) {
	         valor = new Integer(valor.toString());
	      }
	      if (unaClaseParametroCasilla.equals(Long.class)) {
	         valor = new Long(valor.toString());
	      }
	      if (unaClaseParametroCasilla.equals(Short.class)) {
	         valor = new Short(valor.toString());
	      }
	      if (unaClaseParametroCasilla.equals(Byte.class)) {
	         valor = new Byte(valor.toString());
	      }
	      if (unaClaseParametroCasilla.equals(Boolean.class)) {
	         valor = new Boolean(valor.toString());
	      }
	      if (unaClaseParametroCasilla.equals(boolean.class)) {
	         valor = new Boolean(valor.toString()).booleanValue();
	      }
	      if (unaClaseParametroCasilla.equals(BigDecimal.class)) {
	    	  valor = new BigDecimal(valor.toString());
	      }
	      if (unaClaseParametroCasilla.equals(String.class)) {
	         valor = valor.toString();
	      }
	      if(unaClaseParametroCasilla.equals(Date.class)){
	    	 if(tipoDatoFH.equals(IDCasillaFormato.DATO_FECHA) || tipoDatoFH.equals(IDCasillaFormato.DATO_HORA)){
	    		 valor=DFechaHora.convertirDateToInteger((Date) valor);
	    	 }/*fin de if*/
	    	 if(tipoDatoFH.equals(IDCasillaFormato.DATO_FECHA_HORA)){
	    		 String unaFecha = DFechaHora.aplicarPatronFecha((Date) valor, "yyyyMMddHHmmss");
	             if (unaFecha != null) {
	                valor = new Long(unaFecha);
	             }/*fin de if*/
	    	 }/*fin de if*/
	      }/*fin de if*/
	      return valor;
	   }

	   private Class determinarClaseParametro(Class unaClaseGenerica, String nombreAtributo) {

	      Class claseParametro = null;
	      String firmaMetodo = null;
	      Method metodo = null;
	      try {
	         //Se obtiene el método get del atributo para saber el tipo de retorno
	         firmaMetodo = obtenerMetodoGet(nombreAtributo);
	         metodo = unaClaseGenerica.getMethod(firmaMetodo, new Class[] {});
	         claseParametro = metodo.getReturnType();
	      } catch (NoSuchMethodException ex) {
	         // Si el método no se encuentra se verifica si es un booleano que tiene el prefijo 'is'
	         firmaMetodo = obtenerMetodoIs(nombreAtributo);
	         try {
	            metodo = unaClaseGenerica.getMethod(firmaMetodo, new Class[] {});
	            claseParametro = metodo.getReturnType();
	         } catch (NoSuchMethodException ex2) {

	         }
	      }
	      return claseParametro;
	   }

	   public Class determinarClaseCasilla(IDCasillaFormato unaCasillaFormato) {
	      Class unaClaseCasilla = null;

	      if (unaCasillaFormato != null) {

	         if (unaCasillaFormato.getTipoCasilla().equals(IDCasillaFormato.CASILLA_COLUMNA)) {
	            return List.class;
	         }
	         if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_DECIMAL)) {
	            unaClaseCasilla = Double.class;
	         }
	         if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_ENTERO)) {
	            unaClaseCasilla = Long.class;
	         }
	         if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_CADENA)
	             || unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_CADENA_LARGA)) {
	            unaClaseCasilla = String.class;
	         }
	         if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_FECHA)
	             || unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_HORA)
	             || unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_FECHA_HORA)) {
	            unaClaseCasilla = java.util.Date.class;
	         }

	         if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_BOOLEAN)) {
	            unaClaseCasilla = Boolean.class;
	         }
	      }
	      return unaClaseCasilla;
	   }

	    /**
	     * Tipo:		Modificación
	     * Descripción:	Se ajusta la obtención de tipo de datos a sus correspondientes Long e Integer cuando el valor recibido se valida como 
	     * 				no Integer o no Long
	     * Autor:		Nelson Javier Fontecha Rueda (A solicitud de Raúl Beltrán)
	     * Fecha:		Julio 19 de 2011 
	     * 
	     * 
	     * 
	     * Retorna el método de la clase a la cual se va a agregar
	     *
	     * @param unIdCasilla Integer
	     * @param objAtributo Class
	     * @param nombreAtributo String
	     * @param valor Object
	     */
	    public void setValorWboDeCasilla(Integer unIdCasilla, Object objAtributo,
	                                    String nombreAtributo, Object valor) {

	      Method metodo = null;
	      Class clase = objAtributo.getClass();
	      IDFormato unFormato = getDocumento().getFormato();

	      IDGrupoFormato unGrupoFormato = unFormato.getGrupos().getGrupo(getPaginaActual().intValue());
	      IDCasillaFormato unaCasillaFormato = unGrupoFormato.getCasillas().getCasilla(unIdCasilla.intValue());

	      // Primero se verifica el método Get para saber el tipo de dato que
	      // retorna
	      String firmaMetodo = (unaCasillaFormato.getTipoDato().equals(
	         IDCasillaFormato.DATO_BOOLEAN) ? PREFIJO_IS : PREFIJO_GET)
	                           + nombreAtributo.substring(0, 1).toUpperCase()
	                           + nombreAtributo.substring(1);

	      // Si el valor es cadena y está vacia, se asume como nulo, porque si el
	      // atributo es de tipo numérico hay problemas
	      if (valor != null && valor instanceof String
	          && ((String) valor).length() <= 0) {
	         valor = null;
	      }

	      if (unaCasillaFormato != null && valor != null) {
	         Class claseAttr = null;
	         try {
	            // Se obtiene el método get
	            metodo = clase.getMethod(firmaMetodo, new Class[] {});
	            claseAttr = metodo.getReturnType();
	            if (unaCasillaFormato.getTipoCasilla().equals(IDCasillaFormato.CASILLA_COLUMNA)) {
	               claseAttr = List.class;
	            } else {
	               if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_FECHA)
	                   || unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_FECHA_HORA)
	                   || unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_HORA)) {

	                  if (claseAttr.equals(Date.class)) {

	                     if (valor instanceof Long) {
	                        valor = DFechaHora.convertirLongToDate((Long) valor);
	                     } 
	                     else {
	                    	 String strValor=valor.toString();
	                    	 String patron=null;
	                    	 if(strValor!=null){
	                    		 strValor=strValor.trim();
	                    		 if(strValor.length()==LONGITUD_FECHA){
	                    			 patron="yyyyMMdd";
	                    		 }/*fin de if*/
	                    		 else{
	                    			 patron="yyyyMMddHHmmss";
	                    		 }/*fin de else*/
	                    		 valor = DFechaHora.aplicarPatronLiteral(strValor, patron);
	                    	 }/*fin de if*/                        
	                     }
	                  } else if (claseAttr.equals(Integer.class)) {

	                     if (valor instanceof Long){
	                        valor = new Integer (((Long)valor).intValue());
	                     }
	                     else if (!(valor instanceof Integer)) {
	                        valor = new Integer(valor.toString());
	                     }
	                  } else if (claseAttr.equals(Long.class)) {
	                     if (!(valor instanceof Long)) {
	                        valor = new Long(valor.toString());
	                     }
	                  }
	               } // -- if
	               else if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_DECIMAL)) {
	                  valor = new Double(valor.toString());
	                  if(claseAttr == BigDecimal.class){
	                        valor = new BigDecimal(valor.toString());
	                  }
	               } else if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_BOOLEAN)) {

	                  if (claseAttr.equals(boolean.class)) {
	                     valor = new Boolean(valor.toString()).booleanValue();
	                  } else if (claseAttr.equals(Boolean.class)) {
	                     valor = new Boolean(valor.toString());
	                  }
	               } // --else if
	               else {

	                  if (claseAttr.equals(Integer.class)) {
	                     valor = new Integer(valor.toString());
	                  }
	                  if (claseAttr.equals(Long.class)) {
	                     valor = new Long(valor.toString());
	                  }
	                  if (claseAttr.equals(Short.class)) {
	                     valor = new Short(valor.toString());
	                  }
	                  if (claseAttr.equals(Byte.class)) {
	                     valor = new Byte(valor.toString());
	                  }
	               }
	            }

	         } catch (Exception ex2) {
	            logger.error("error obteniendo atributo " + nombreAtributo+ " -> " + ex2.getMessage());
	         }

	         if (claseAttr != null) {
	            try {
	               // Ahora si se invoca el método set
	               firmaMetodo = obtenerMetodoSet(nombreAtributo);
	               // La clase 'claseAttr' es la del parámetro del método
	               metodo = clase.getMethod(firmaMetodo,new Class[] {claseAttr});
	               metodo.invoke(objAtributo, new Object[] {valor});
	            } catch (Exception ex) {
	               logger.error("error invocando atributo " + nombreAtributo+ " -> " + ex.getMessage());
	            }
	         } // -- if (claseAttr != null)
	      } // -- if()

	   } // -- setValorWboDeCasilla()

	   public Object obtenerInstancia(Class unaClase) {
	      if (unaClase.equals(Double.class)) {
	         return new Double(0);
	      }
	      if (unaClase.equals(Long.class)) {
	         return new Long(0);
	      }
	      if (unaClase.equals(String.class)) {
	         return new String();
	      }
	      if (unaClase.equals(java.util.Date.class)) {
	         return null;
	      }
	      if (unaClase.equals(Boolean.class)) {
	         return new Boolean(false);
	      }
	      return null;
	   }

	   public void setDocumento(IDDocumento unDocumento) {
	      if (unDocumento != null) {
	         documento = unDocumento;
	      }
	   }

	   /**
	    * Permite obtener un documento como representación de los datos de una
	    * pantalla. Este método garantiza que el objeto IDDocumento no sea nulo.
	    *
	    * @return IDDocumento
	    */
	   public IDDocumento getDocumento() {

	      // Si ya existe un numero de documento se consulta y se conforma el
	      // objeto IDDocumento.

	      if (numeroDocumento != null) {

	         // Solo se consulta si el objeto no ha sido previamente consultado.
	         if (documento == null) {

	            try {

	               DCmdAccConsDocumentoES miComandoDocumento = (DCmdAccConsDocumentoES)
	                                                           getAccion("entradasalida.DCmdAccConsDocumentoES");

	               miComandoDocumento.inicializarConsPorId(numeroDocumento.longValue(), 1, getFormato().getId());
	               miComandoDocumento.ejecutar();
	               documento = miComandoDocumento.getDocumento();

	            } catch (DExcepcion unaExcepcion) {
	            	unaExcepcion.printStackTrace();
	            }
	         }
	      }

	      /**
	       * Es posible que número del documento no existe o no es válido, para
	       * este caso el documento se construye en blanco conteniendo solo un
	       * objeto IDFormato.
	       */

	      if (documento == null) {

	         try {
	            documento = DDocumentoFactory.getDocumentoPorDefecto();
	            documento.setFormato(getFormato());
	            documento.getFormato().setFormatoEntradaTO(DDocumentoUtil.getFormatoEntrada(documento
	                                                .getIdFormato(),documento.getVersionFormato(),
	                                                DTipoEntrada.DILIGENCIAMIENTO_WEB));
	            documento.getGrupos().getGrupo(1).addOcurrencia();

	         } catch (DExcepcion unaExcepcion) {
	        	 unaExcepcion.printStackTrace();
	         }

	         /**
	          * Como el objeto IDDocumento este vacío entonces el número que lo
	          * representa debe estar null.
	          */
	         numeroDocumento = null;
	      }
	      return documento;
	   }

	   public final IDFormato getFormato() {

	      if (formato == null) {
	         try {
	            DCmdAccConsFormato miComando = null;

	            miComando = (DCmdAccConsFormato) getAccion("entradasalida.DCmdAccConsFormato");
	            miComando.inicializar(getFormatoDocumento(),getVersionDocumento(),
	                                  IDFormato.ENTRADA_DILIGENCIAMIENTO_ADMITIVO);
	            miComando.ejecutar();
	            formato = miComando.getFormato();
	         } catch (DExcepcion unaExcepcion) {
	        	 unaExcepcion.printStackTrace();
	         }
	      }
	      return formato;
	   }

	   /**
	    * Permite realizar la conversión de los campos de una pantalla ó Wbo a un
	    * documento con un formato especifico.
	    *
	    * @param unWboInspeccionar Object
	    */
	   public void convertirWboToDocumento(Object unWboInspeccionar) {

	      logger.info("Inicio proceso de conversion de WBO a Documento");

	      Class unaClase = unWboInspeccionar.getClass();
	      // Esta linea se quito para iterar los atributos del mapa y no de los
	      // atributos GET del WBO
	      // List unosAtributos = obtenerAtributos(unWboInspeccionar);

	      TreeMap<Integer, Object> casillasValor = new TreeMap<Integer, Object>();

	      Map atributosCasilla = getAtributosCasilla();
	      Iterator it = atributosCasilla.keySet().iterator();
	      String nomAtributoWBO;
	      Object unObjetoCasilla;
	      // Se itera sobre los atributos del mapa de atributos
	      while (it.hasNext()) {
	         // for (int i = 0; i < unosAtributos.size(); i++) {

	         // String nombreAtributo = (String) unosAtributos.get(i);
	         nomAtributoWBO = (String) it.next();

	         // Object unObjetoCasilla =
	         // getAtributosCasilla().get(nombreAtributo);
	         unObjetoCasilla = atributosCasilla.get(nomAtributoWBO);

	         Integer idCasilla = null;

	         if (unObjetoCasilla instanceof DCasillaPKTO) {

	            DCasillaPKTO unaCasillaPK = (DCasillaPKTO) unObjetoCasilla;
	            
	            if (unaCasillaPK.getIdeGrupo().intValue() == getPaginaActual().intValue()) {
	               idCasilla = unaCasillaPK.getIdeCasilla();
	            }

	         } else if (unObjetoCasilla instanceof String) {
	            /** Manejo casilla por medio del código concepto de negocio */
	            IDCasillaFormato casFto = getFormato().getGrupos().getGrupo(
	               getPaginaActual().intValue()).getCasillas().getCasilla((String) unObjetoCasilla);
	            /**
	             * Asegura que la casilla sea del grupo que se está trabajando
	             */
	            if (casFto != null && getFormato().getGrupos().getGrupo(getPaginaActual().intValue()).getCasillas()
	                .getCasilla(casFto.getId()) != null) {
	               idCasilla = new Integer(casFto.getId());
	            }

	         } else if (unObjetoCasilla instanceof DCasillaNegocioPKTO) {
	            /**
	             * Manejo casilla por medio del ide concepto de negocio
	             */
	            IDCasillaFormato casFto = getFormato().getGrupos().getGrupo(
	               getPaginaActual().intValue()).getCasillas().getCasilla(
	                  (DCasillaNegocioPKTO) unObjetoCasilla);

	            /**
	             * Asegura que la casilla sea del grupo que se está trabajando
	             */
	            if (casFto != null
	                && getFormato().getGrupos().getGrupo(getPaginaActual().intValue()).getCasillas()
	                .getCasilla(casFto.getId()) != null) {
	               idCasilla = new Integer(casFto.getId());
	            }

	         } else if (unObjetoCasilla instanceof int[]) {
	            /**
	             * La primera posición representa el concepto de negocio y la
	             * segunda el grupo. Se debe utilizar cuando un concepto de
	             * negocio se repite en diferentes grupos.
	             */

	            /**
	             * Se verifica que la página actual sea igual al grupo de la
	             * casilla
	             */
	            if (((int[]) unObjetoCasilla)[1] == getPaginaActual().intValue()) {
	               IDCasillaFormato casFto = getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                                         .getCasillas().getCasilla(new DCasillaNegocioPKTO(
	                                               ((int[]) unObjetoCasilla)[0]));
	               if (casFto != null && getFormato().getGrupos().getGrupo(
	                      getPaginaActual().intValue()).getCasillas()
	                   .getCasilla(casFto.getId()) != null) {
	                  idCasilla = new Integer(casFto.getId());
	               }
	            }

	         } else {
	            idCasilla = (Integer) unObjetoCasilla;
	         }

	         unaClase = unWboInspeccionar.getClass();
	         if (idCasilla != null) {
	            Object objAtributo = unWboInspeccionar;
	            String unaFirmaMetodo;
	            // Revisa cada atributo que se encuentre separado por '.'
	            StringTokenizer strToken = new StringTokenizer(nomAtributoWBO, ".");
	            Object unValor = null;
	            Method unMetodo = null;
	            String nombreAtributo;
	            while (strToken.hasMoreElements()) {
	               nombreAtributo = strToken.nextToken();

	               unaFirmaMetodo = obtenerMetodoGet(nombreAtributo);

	               try {
	                  if (objAtributo != null) {
	                     // Si el objeto actual es una lista, lo que se hace
	                     // es extraer los valores de los atributos en una
	                     // lista
	                     if (objAtributo instanceof List) {
	                        unValor = obtenerValoresDeListaTOs((List) objAtributo, nombreAtributo);
	                     } else {
	                        try {
	                           unMetodo = unaClase.getMethod(unaFirmaMetodo, new Class[] {});
	                        } catch (NoSuchMethodException ex) {
	                           // Si el método no se encuentra se verifica
	                           // que
	                           // sea un booleano que tiene el prefijo 'is'
	                           unaFirmaMetodo = obtenerMetodoIs(nombreAtributo);
	                           try {
	                              unMetodo = unaClase.getMethod(unaFirmaMetodo, new Class[] {});
	                           } catch (NoSuchMethodException ex2) {
	                              String error = "No se pudo obtener el atributo del WBO: " + nomAtributoWBO;
	                              throw new DExcepcion(error, error);
	                           }
	                        }
	                        unValor = unMetodo.invoke(objAtributo,new Object[] {});
	                     }
	                  }
	                  if (strToken.hasMoreElements()) {
	                     objAtributo = unValor;
	                     if (objAtributo != null)
	                        unaClase = objAtributo.getClass();
	                  } else {
	                     // Coloca el último valor retornado
	                	 casillasValor.put(idCasilla, unValor);
	                  }
	               } catch (Exception unaExcepcion) {
	                  unaExcepcion.printStackTrace();
	               }
	            }
	         }
	      } // -- while (it.hasNext())
	      /**
	       * Se buscan casillas columna que excedan el máximo número de filas.
	       */
	      establecerMaximoNumOcurrencias(casillasValor);

	      /**
	       * Se fijaron los valores de las casillas en el documento.
	       */
	      establecerValoresCasilla(casillasValor);

	      logger.info("Fin proceso de conversion de WBO a Documento");
	   }

	   /**
	    * Obtiene los valores correspondientes a un atributo de cada uno de los TOs
	    * que están dentro de una lista
	    *
	    * @param lstTos
	    *            List
	    * @param nombreAtributo
	    *            String
	    * @return List
	    */
	   private List obtenerValoresDeListaTOs(List lstTos, String nombreAtributo) {
	      List lstValoresCasilla = null;
	      if (lstTos != null) {
	         lstValoresCasilla = new ArrayList();
	         try {
	            Iterator it = lstTos.iterator();
	            Object toObject;
	            Class unaClase;
	            Method unMetodo;
	            Object unValor;
	            String unaFirmaMetodo;
	            while (it.hasNext()) {
	               toObject = it.next();
	               unaClase = toObject.getClass();
	               unMetodo = null;
	               try {
	                  unaFirmaMetodo = PREFIJO_GET + nombreAtributo.substring(0, 1).toUpperCase()
	                                   + nombreAtributo.substring(1);
	                  unMetodo = unaClase.getMethod(unaFirmaMetodo,new Class[] {});
	               } catch (NoSuchMethodException ex) {
	                  // Si el método no se encuentra se verifica que
	                  // sea un booleano que tiene el prefijo 'is'
	                  unaFirmaMetodo = PREFIJO_IS + nombreAtributo.substring(0, 1).toUpperCase()
	                                   + nombreAtributo.substring(1);
	                  try {
	                     unMetodo = unaClase.getMethod(unaFirmaMetodo,new Class[] {});
	                  } catch (NoSuchMethodException ex2) {
	                     String error = "No se pudo obtener el atributo del TO de la lista: " + nombreAtributo;
	                     throw new DExcepcion(error, error);
	                  }
	               }
	               unValor = unMetodo.invoke(toObject, new Object[] {});
	               lstValoresCasilla.add(unValor);
	            }
	         } catch (Exception e) {
	        	 e.printStackTrace();
	         }
	      }
	      return lstValoresCasilla;
	   }

	   private void establecerMaximoNumOcurrencias(
	      TreeMap<Integer, Object> casillasValor) {

	      Iterator<Integer> it = casillasValor.keySet().iterator();

	      Integer grupo = getPaginaActual();
	      int numOcurrencias = 0;
	      Integer idCasilla;
	      Object valor;
	      while (it.hasNext()) {
	         idCasilla = it.next();
	         valor = casillasValor.get(idCasilla);
	         if (valor instanceof Collection) {
	            IDCasillaFormato casFormato = getFormato().getGrupos().getGrupo(grupo).getCasillas().
	                                          getCasilla(idCasilla);
	            List listaValores = (List) valor;
	            numOcurrencias = 0;
	            // Si se trata de una casilla columna, calcula el número de
	            // ocurrencias según el máximo de iteraciones x Hoja
	            if (casFormato instanceof IDCasillaColumnaFto) {
	               IDCasillaColumnaFto casColumnaFto = (IDCasillaColumnaFto)casFormato;
	               if (listaValores.size() > casColumnaFto.getNumFilas()) {
	                  numOcurrencias = (int) Math.ceil(listaValores.size()
	                     / (double) casColumnaFto.getNumFilas());
	               }
	            } else {
	               // Si la casilla es simple, el número de ocurrencias es el
	               // tamaño de la lista
	               numOcurrencias = listaValores.size();
	            }
	            // Número de ocurrencias existente
	            int ocActual = getDocumento().getGrupos().getGrupo(getPaginaActual().intValue()).getOcurrencias().length;
	            // Calcula el número de ocurrencias que debería generar. Si el
	            // número es negativo no haría nada
	            numOcurrencias -= ocActual;
	            for (int i = 1; i <= numOcurrencias; i++) {
	               // Se agrega una nueva ocurrencia
	               getDocumento().getGrupos().getGrupo(getPaginaActual().intValue()).addOcurrencia();
	            }
	         }
	      }
	   } // -- establecerMaximoNumOcurrencias()

	   public Map getCasillasIdentificadoras() {

	      Map unasCasillasIdentificadoras = new HashMap();

	      if (numeroDocumento != null && numeroDocumento.longValue() > 0) {

	         try {
	            DCmdAccConsIdentificadorDoc miComando = (DCmdAccConsIdentificadorDoc) getAccion(
	               "entradasalida.DCmdAccConsIdentificadorDoc");
	            miComando.inicializarConsPorId(numeroDocumento.longValue(), 1,false, getFormato().getId());
	            miComando.ejecutar();

	            DIdentificadorDoc unIdentificadorDocumento = miComando.getIdentificadorDoc();

	            if (unIdentificadorDocumento != null) {
	               unasCasillasIdentificadoras = unIdentificadorDocumento.getCasIdentifiacadoras();
	            } else {
//	               administrarMensaje(logger, 0, IDConstantesNuevaCuenta.COD_TIPO_ERROR,"No existe el documento",
//	                                  "No existe un documento con ese número "+ numeroDocumento);
	               logger.error("No existe un documento con ese número "+ numeroDocumento);	               
	            }
	         } catch (DExcepcion unaExcepcion) {
	            unaExcepcion.printStackTrace();
	         }
	      }
	      return unasCasillasIdentificadoras;
	   }

	   public void setNumeroDocumento(Long unNumeroDocumento) {
	      if (unNumeroDocumento != null) {
	         numeroDocumento = unNumeroDocumento;
	      }
	   }

	   /**
	    * Permite obtener un número de un documento ya existente o de uno nuevo.
	    *
	    * @return String
	    */
	   public Long getNumeroDocumento() {	      
	      return numeroDocumento;
	   }

	   /**
	    *
	    * @return int
	    */
	   public abstract int getFormatoDocumento();

	   /**
	    *
	    * @return int
	    */
	   public abstract int getVersionDocumento();

	   public abstract Map<Integer, String> getGruposPaginas();

	   /**
	    *
	    * @return Map
	    */
	   public abstract Map getAtributosCasilla();

//	   public String getCodigoFuncionarioAutorizado() {
//	      if (codigoFuncionarioAutorizado == null) {
//
//	         if (isPersonaUsuarioDIAN()) {
//	            codigoFuncionarioAutorizado = String.valueOf(getContextoSeguridad().getIdeUsuario());
//	         }
//	      }
//	      return codigoFuncionarioAutorizado;
//	   }

	   public void setCodigoFuncionarioAutorizado(String unCodigoFuncionario) {
	      if (unCodigoFuncionario != null) {
	         codigoFuncionarioAutorizado = unCodigoFuncionario;
	      }
	   }

//	   public String getCodigoCargoFuncionario() {
//	      if (getContextoSeguridad().getIdeCargoFuncionarioDIAN() != null) {
//	         return getContextoSeguridad().getIdeCargoFuncionarioDIAN()
//	            .toString();
//	      }
//	      return null;
//	   }

	   public void setCodigoCargoFuncionario(String unCodigoCargo) {
	   }

	   public Date getFechaTransaccion() {
	      if (fechaTransaccion == null) {
	         fechaTransaccion = new Date();
	      }
	      return fechaTransaccion;
	   }

	   public void setFechaTransaccion(Date unaFechaTransaccion) {
	      if (unaFechaTransaccion != null) {
	         fechaTransaccion = unaFechaTransaccion;
	      }
	   }

	   /**
	    * Permite establecer los valores de una pantalla ó Wbo a un documento de
	    * acuerdo a unas casillas.
	    *
	    * @param unasCasillasValor
	    *            Map
	    */
	   private void establecerValoresCasilla(Map unasCasillasValor) {

	      ArrayList<Object> listaFaltantes = new ArrayList<Object>();

	      if (unasCasillasValor == null || unasCasillasValor.size()==0) {
	         return;
	      }
	      /**
	       * Se iteran las ocurrencias ya calculadas.
	       */
	      for (int i = 1; i <= getDocumento().getGrupos().getGrupo(
	         getPaginaActual().intValue()).getOcurrencias().length; i++) {
	         getDocumento().getGrupos().getGrupo(getPaginaActual().intValue()).getOcurrencia(new Integer(i));
	         setOcurrenciaActual(new Integer(i));

	         Iterator unIterador = unasCasillasValor.keySet().iterator();

	         IDFormato unFormato = getDocumento().getFormato();
	         IDGrupoFormato unGrupoFormato = unFormato.getGrupos().getGrupo(getPaginaActual().intValue());

	         while (unIterador.hasNext()) {

	            Integer unIdCasilla = (Integer) unIterador.next();
	            Object unValorCasilla = unasCasillasValor.get(unIdCasilla);
	            IDCasilla unaCasilla = getCasilla(unIdCasilla.intValue(),getPaginaActual().intValue(),
	                                              getOcurrenciaActual().intValue());

	            try {
	               if (unaCasilla != null) {

	                  IDCasillaFormato unaCasillaFormato = unGrupoFormato.getCasillas().getCasilla(
	                        unIdCasilla.intValue());

	                  if (unaCasilla instanceof IDCasillaColumnaDoc) {

	                     IDCasillaColumnaFto unaCasillaColumnaFormato = (IDCasillaColumnaFto) unaCasillaFormato;

	                     Collection unosValoresCasilla = (Collection)unValorCasilla;

	                     IDCasillaColumnaDoc unaCasillaColumna = (IDCasillaColumnaDoc) unaCasilla;

	                     Iterator unIteradorCasilla = unaCasillaColumna.iterator();

	                     while (unIteradorCasilla.hasNext()) {
	                        ((IDCasilla) unIteradorCasilla.next()).setValor(null);
	                     }

	                     if (unosValoresCasilla == null || unosValoresCasilla.size() <= 0) {
	                        continue;
	                     }

	                     int numeroFilasMax = unaCasillaColumnaFormato.getNumFilas();
	                     int cantidadFilasAdicionadas = 1;

	                     Iterator unIteradorValorCasilla = unosValoresCasilla.iterator();

	                     listaFaltantes = new ArrayList<Object>();

	                     while (unIteradorValorCasilla.hasNext()) {

	                        Object valor = unIteradorValorCasilla.next();

	                        if (cantidadFilasAdicionadas <= numeroFilasMax) {

	                           if (!unaCasillaColumna.irA(cantidadFilasAdicionadas)) {
	                              unaCasillaColumna.irA(unaCasillaColumna.addFila());
	                           }

	                           if (valor instanceof java.util.Date) {
	                              valor = asignarCasillasFecha(valor,unaCasillaFormato);
	                           }
	                           unaCasillaColumna.setValor(valor);
	                           cantidadFilasAdicionadas++;

	                        } else {
	                           /**
	                            * Se añaden las filas que faltaron por
	                            * desborde
	                            */
	                           listaFaltantes.add(valor);
	                        }
	                        /**
	                         * Se guardan las faltantes de una casilla.
	                         */
	                        mapColumnas.put(unIdCasilla, listaFaltantes);
	                     }
	                  } else {
	                     // Se verifica si los valores son una lista.
	                     Object valor;
	                     if (unValorCasilla instanceof List
	                         || unValorCasilla instanceof Collection) {
	                        // Si los valores vienen en una lista, se
	                        // obtiene solo el valor del indice del arreglo
	                        // de ocurrencias
	                        // es decir que cada valor de la lista quedará
	                        // en una ocurrencia distinta
	                    	 if(((List)unValorCasilla).size() > 0)
	                    		 valor = ((List) unValorCasilla).get(i - 1);
	                    	 else
	                    		 valor = null;
	                     } else {
	                    		valor = unValorCasilla;
	                     }
	                     if (valor instanceof java.util.Date) {
	                        valor = asignarCasillasFecha(valor,
	                           unaCasillaFormato);
	                     }
	                     unaCasilla.setValor(valor);
	                  }
	               }
	            } catch (Exception unaExcepcion) {
	               unaExcepcion.printStackTrace();
	            }
	         }

	         Iterator<Integer> itMap = mapColumnas.keySet().iterator();
	         /**
	          * Se reemplaza la casilla con la colección de faltantes para que la
	          * nueva ocurrencia llene esos valores.
	          */
	         while (itMap.hasNext()) {
	            Integer casilla = itMap.next();
	            Collection<Object> listaValores = (Collection<Object>)
	               unasCasillasValor
	               .get(casilla);
	            if (listaValores == null) {
	               listaValores = new ArrayList<Object>();
	            }
	            listaValores.clear();
	            listaValores.addAll(mapColumnas.get(casilla));
	         }

	      }
	   } // -- establecerValoresCasilla()

	   private Object asignarCasillasFecha(Object unValorCasilla,
	                                       IDCasillaFormato unaCasillaFormato) {

	      if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_FECHA)
	          || unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_HORA)) {

	         unValorCasilla = DFechaHora.convertirDateToInteger((Date) unValorCasilla);
	      }

	      if (unaCasillaFormato.getTipoDato().equals(IDCasillaFormato.DATO_FECHA_HORA)) {

	         String unaFecha = DFechaHora.aplicarPatronFecha((Date) unValorCasilla, "yyyyMMddHHmmss");
	         if (unaFecha != null) {
	            unValorCasilla = new Long(unaFecha);
	         }
	      }
	      return unValorCasilla;
	   }

	private Map<Integer, String> mapearCasillasAtributos(){

	   Map<Integer, String> casillasAtributos = new HashMap();

	   //Map casillasValor = obtenerValoresCasillaPagina();
	Map atributosCasilla = getAtributosCasilla();
	String nombreAtributoWBO;
	Object unObjetoCasilla;
	Iterator it = atributosCasilla.keySet().iterator();
	while (it.hasNext()) {

	   // for (int i = 0; i < unosAtributos.size(); i++) {
	   nombreAtributoWBO = (String) it.next();
	   // String nombreAtributo = (String) unosAtributos.get(i);

	   // Object unObjetoCasilla =
	   // getAtributosCasilla().get(nombreAtributo);
	   unObjetoCasilla = atributosCasilla.get(nombreAtributoWBO);
	   Integer idCasilla = null;

	   IDCasillaFormato casFto = null;
	   if (unObjetoCasilla != null) {
	      if (unObjetoCasilla instanceof DCasillaPKTO) {
	         DCasillaPKTO unaCasillaPK = (DCasillaPKTO) unObjetoCasilla;

	         /**
	          * Se cargan las casillas solo de esa página.
	          */
	         if (unaCasillaPK.getIdeGrupo().intValue() ==
	             getPaginaActual().intValue()) {
	            idCasilla = ((DCasillaPKTO) unObjetoCasilla).getIdeCasilla();
	         }
	      } else if (unObjetoCasilla instanceof String) {
	         /**
	          * Manejo casilla por medio del código concepto de
	          * negocio
	          */
	         casFto = getFormato().getGrupos().getGrupo(getPaginaActual().
	            intValue()).getCasillas().getCasilla((String) unObjetoCasilla);

	         /**
	          * Asegura que la casilla sea del grupo que se está
	          * trabajando
	          */
	         if (casFto != null &&
	             getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	             .getCasillas().getCasilla(casFto.getId()) != null) {
	            idCasilla = new Integer(casFto.getId());
	         }

	      } else if (unObjetoCasilla instanceof DCasillaNegocioPKTO) {

	         /**
	          * Manejo casilla por medio del ide concepto de negocio
	          */
	         casFto = getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                  .getCasillas().getCasilla((DCasillaNegocioPKTO)
	                                            unObjetoCasilla);

	         /**
	          * Asegura que la casilla sea del grupo que se está trabajando
	          */
	         if (casFto != null &&
	             getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	             .getCasillas().getCasilla(casFto.getId()) != null) {
	            idCasilla = new Integer(casFto.getId());
	         }
	      } else if (unObjetoCasilla instanceof int[]) {
	         /**
	          * La primera posición representa el concepto de negocio
	          * y la segunda el grupo. Se debe utilizar cuando un
	          * concepto de negocio se repite en diferentes grupos.
	          */

	         /**
	          * Se verifica que la página actual sea igual al grupo
	          * de la casilla
	          */
	         if (((int[]) unObjetoCasilla)[1] == getPaginaActual().intValue()) {
	            casFto = getFormato().getGrupos().getGrupo(getPaginaActual().
	               intValue())
	                     .getCasillas().getCasilla(new DCasillaNegocioPKTO(
	                        ((int[]) unObjetoCasilla)[0]));
	            if (casFto != null &&
	                getFormato().getGrupos().getGrupo(getPaginaActual().intValue())
	                .getCasillas().getCasilla(casFto.getId()) != null) {
	               idCasilla = new Integer(casFto.getId());
	            }
	         }
	      } else {
	         idCasilla = (Integer) unObjetoCasilla;
	      }
	   }

	   if (idCasilla != null) {
	      casillasAtributos.put(idCasilla, nombreAtributoWBO);
	   }

	}//-- while()
	   return casillasAtributos;
	}

	    /**
	     * Retorna el ó los valores de una casilla
	     *
	     * @param ftoCasilla IDCasillaFormato Formato de la casilla
	     * @param esAtributoLista boolean Indica si el atributo del WBO para hacer
	     *   el set es una Lista
	     * @return Object
	     */
	    private Object obtenerValoresCasillaPagina(IDCasillaFormato ftoCasilla, boolean esAtributoLista) {

	      Integer idCasilla = new Integer(ftoCasilla.getId());
	      Object valorCasilla = null;

	      //Se obtiene el grupo correspondiente a la página actual
	      IDGrupoDoc unGrupo = getDocumento().getGrupos().getGrupo(getPaginaActual().intValue());

	      if (unGrupo != null) {
	         Integer idOcurrencia;
	         IDOcurrencia ocurrencia;
	         IDCasilla casilla;

	         //Si el atributo del Wbo es de tipo lista, se crea una lista para guardar los valores de las casillas
	         List listaValores = null;
	         if (esAtributoLista) {
	            listaValores = new ArrayList();
	         }

	         //Se iteran las ocurrencias para obtener todos los valores de las diferentes ocurrencias.
	         //En caso de que el atributo del Wbo no sea una lista, solo se tomará el valor de la primera ocurrencia
	         Iterator it = unGrupo.getIdsOcurrencias().iterator();
	         while (it.hasNext()) {
	            idOcurrencia = (Integer) it.next();
	            ocurrencia = unGrupo.getOcurrencia(idOcurrencia);

	            if (ocurrencia != null) {
	               casilla = ocurrencia.getValorCasilla(idCasilla);
	               if (casilla != null) {
	                  //Se evalua si la casilla es columna
	                  if (ftoCasilla instanceof IDCasillaColumnaFto) {

	                     IDCasillaColumnaDoc casillaColumna = (IDCasillaColumnaDoc) casilla;

	                     if (esAtributoLista) { //Si es atributo tipo lista, se agregan los valores de cada iteración de la casilla columna a la lista de valores
	                        int numFilas = casillaColumna.getNumFilas();
	                        for (int i = 1; i <= numFilas; i++) {
	                           casillaColumna.irA(i);
	                           listaValores.add(casillaColumna.getValorCadena());
	                        }
	                     } else { //Si el atributo del Wbo no es una lisa, se toma el valor del primer item de la casilla
	                        casillaColumna.irA(1);
	                        valorCasilla = casilla.getValorCadena();
	                     }
	                  } else { //if (ftoCasilla instanceof IDCasillaColumnaFto)
	                     //Se obtiene el valor de la casilla
	                     valorCasilla = casilla.getValorCadena();
	                     //Permite que vayan valores nulos y no por defecto
	                     //Cuando el atributo del Wbo sea una lista, se agrega el valor de la casilla a la lista
	                     if (esAtributoLista) {
	                        listaValores.add(valorCasilla);
	                     }

	                  } //else

	               } //if (casilla != null)
	            } //if (ocurrencia != null)
	            //Si el atributo del Wbo no es una lista, se sale del ciclo para no recorrer las demás ocurrencias
	            if (!esAtributoLista) {
	               break;
	            }
	         } //while (it.hasNext())

	         //Si el atributo es una lista, a la variable de resultado se le asigna la lista
	         if (esAtributoLista) {
	            valorCasilla = listaValores;
	         }
	      } //if (unGrupo != null)

	      return valorCasilla;
	   }//obtenerValoresCasillaPagina()


	   /**
	    * Permite obtener una casilla en particular de un documento.
	    *
	    * @param idCasilla  int
	    * @param unIdGrupo int
	    * @param unIdOcurrencia int
	    * @return IDCasilla
	    */
	   private IDCasilla getCasilla(int idCasilla, int unIdGrupo, int unIdOcurrencia) {

	      IDGrupoDoc unGrupo = getDocumento().getGrupos().getGrupo(unIdGrupo);
	      IDCasilla unaCasilla = null;

	      if (unGrupo != null) {
	         IDOcurrencia unaOcurrencia = unGrupo.getOcurrencia(unIdOcurrencia);

	         if (unaOcurrencia != null) {
	            unaCasilla = unaOcurrencia.getValorCasilla(idCasilla);
	         }
	      }
	      return unaCasilla;
	   }

	   public Integer getOcurrenciaActual() {
	      if (numeroOcurrenciaActual == null) {
	         numeroOcurrenciaActual = new Integer(1);
	      }
	      return numeroOcurrenciaActual;
	   }

	   public void setOcurrenciaActual(Integer unNumeroOcurrencia) {
	      if (unNumeroOcurrencia != null) {
	         if (numeroOcurrenciaActual != null
	             && numeroOcurrenciaActual.equals(new Integer(999))) {
	            throw new NullPointerException();
	         }

	         numeroOcurrenciaActual = unNumeroOcurrencia;
	      }
	   }

//	   public String cambioPagina() {
//
//	      Map paginas = getGruposPaginas();
//	      String unForward = null;
//
//	      if (paginas == null) {
//	         unForward = null;
//	      } else {
//	         unForward = (String) paginas.get(getPaginaActual());
//	      }
//
//	      setPaginaActual((Integer) getRequest().getAttribute(IDConstantesWeb.NOM_PARAM_PAGINA_ANTERIOR));
//	      convertirWboToDocumento(this);
//	      setPaginaActual((Integer) getRequest().getAttribute(IDConstantesWeb.NOM_PARAM_PAGINA_SELECCIONADA));
//	      setOcurrenciaActual(new Integer(1));
//
//	      int[] unosIdsOcurrencia = getDocumento().getGrupos().getGrupo(
//	         getPaginaActual().intValue()).getOcurrencias();
//	      Integer unTotalOcurrenciasPagina = null;
//
//	      if (unosIdsOcurrencia != null) {
//	         unTotalOcurrenciasPagina = new Integer(unosIdsOcurrencia.length);
//	      }
//	      if (unTotalOcurrenciasPagina == null
//	          || unTotalOcurrenciasPagina.intValue() <= 0) {
//	         getDocumento().getGrupos().getGrupo(getPaginaActual().intValue()).addOcurrencia();
//	      }
//
//	      convertirDocumentoToWbo(this);
//
//	      return unForward;
//	   }

//	   public String cambioOcurrencia() {
//
//	      Map paginas = getGruposPaginas();
//	      String unForward = null;
//
//	      if (paginas == null) {
//	         unForward = null;
//	      } else {
//	         unForward = (String) paginas.get(getPaginaActual());
//	      }
//
//	      setOcurrenciaActual((Integer) getRequest().getAttribute(IDConstantesWeb.NOM_PARAM_OCURRENCIA_ANTERIOR));
//	      convertirWboToDocumento(this);
//	      setOcurrenciaActual((Integer) getRequest().getAttribute(IDConstantesWeb.NOM_PARAM_OCURRENCIA_SELECCIONADA));
//	      convertirDocumentoToWbo(this);
//
//	      return unForward;
//	   }

	   public String anteriorPagina() {

	      int miPaginaActual = getPaginaActual().intValue() - 1;

	      Map paginas = getGruposPaginas();
	      String unForward = null;

	      if (paginas == null) {
	         unForward = null;
	      } else {
	         unForward = (String) paginas.get(new Integer(miPaginaActual));
	      }

	      if (miPaginaActual > 0 && unForward != null) {
	         convertirWboToDocumento(this);
	         setPaginaActual(new Integer(miPaginaActual));
	         setOcurrenciaActual(new Integer(1));
	         convertirDocumentoToWbo(this);
	      }
	      return unForward;
	   }

	   public String siguientePagina() {

	      int miPaginaActual = getPaginaActual().intValue() + 1;

	      Map paginas = getGruposPaginas();
	      String unForward = null;

	      if (paginas == null) {
	         unForward = null;
	      } else {
	         unForward = (String) paginas.get(new Integer(miPaginaActual));
	      }

	      if (miPaginaActual <= getTotalPaginas().intValue() && unForward != null) {
	         convertirWboToDocumento(this);
	         setPaginaActual(new Integer(miPaginaActual));
	         setOcurrenciaActual(new Integer(1));

	         int[] unosIdsOcurrencia = getDocumento().getGrupos().getGrupo(
	            getPaginaActual().intValue()).getOcurrencias();
	         Integer unTotalOcurrenciasPagina = null;

	         if (unosIdsOcurrencia != null) {
	            unTotalOcurrenciasPagina = new Integer(unosIdsOcurrencia.length);
	         }
	         if (unTotalOcurrenciasPagina == null
	             || unTotalOcurrenciasPagina.intValue() <= 0) {
	            getDocumento().getGrupos().getGrupo(getPaginaActual().intValue()).addOcurrencia();
	         }

	         // convertirDocumentoToWbo(this);
	      }

	      return unForward;
	   }

	   public String removerCopia() {

	      IDGrupoDoc unGrupo = getDocumento().getGrupos().getGrupo(
	         getPaginaActual().intValue());

	      if (unGrupo != null) {
	         /**
	          * todo se debe remover una copia u ocurrencia.
	          */
	      }
	      return null;
	   }

	   public String crearCopia() {
	      IDGrupoDoc unGrupo = getDocumento().getGrupos().getGrupo(
	         getPaginaActual().intValue());

	      if (unGrupo != null) {
	         convertirWboToDocumento(this);
	         numeroOcurrenciaActual = new Integer(unGrupo.addOcurrencia());
	         convertirDocumentoToWbo(this);
	      }
	      return null;
	   }

	   public boolean isPaginaRepetible() {
	      IDFormato unFormato = getDocumento().getFormato();
	      IDGrupoFormato unGrupoFormato = unFormato.getGrupos().getGrupo(
	         getPaginaActual().intValue());

	      if (unGrupoFormato.isRepetible() == 'S') {
	         return true;
	      }
	      return false;
	   }

	   public Integer getPaginaActual() {
	      if (paginaActual == null) {
	         paginaActual = new Integer(1);
	      }
	      return paginaActual;
	   }

	   public void setPaginaActual(Integer unaPaginaActual) {
	      if (unaPaginaActual != null) {
	         paginaActual = unaPaginaActual;
	      }
	   }

	   public Integer getTotalPaginas() {
	      if (totalPaginas == null) {
	         totalPaginas = new Integer(getFormato().getGrupos().getConteo());
	      }
	      return totalPaginas;
	   }

	   public Integer getTotalOcurrenciasPagina() {
	      int[] unosIdsOcurrencia = getDocumento().getGrupos().getGrupo(
	         getPaginaActual().intValue()).getOcurrencias();

	      if (unosIdsOcurrencia != null) {
	         totalOcurrenciasPagina = new Integer(unosIdsOcurrencia.length);
	      }

	      if (totalOcurrenciasPagina == null
	          || totalOcurrenciasPagina.intValue() <= 0) {
	         totalOcurrenciasPagina = new Integer(1);
	      }
	      return totalOcurrenciasPagina;
	   }

	   public void setTotalPaginas(Integer unTotalPaginas) {
	      ;
	   }

	   public void setFormato(IDFormato unFormato) {
	      if (unFormato != null) {
	         this.formato = unFormato;
	      }
	   }

	   /***
	    * Proceso de Formalización
	    */

	   private String nubePuntosXML;
	   private boolean validaNubePuntos;
	   private List preguntasCasillas = null;
	   private String nomFuncionario;

	   public List getPreguntasCasillas() {
	      return preguntasCasillas;
	   }

	   public void setPreguntasCasillas(List unasPreguntas) {
	      preguntasCasillas = unasPreguntas;
	   }

//	   public String consultarPreguntasCasillas() {
//
//	      preguntasCasillas = new ArrayList();
//
//	      List keys = new ArrayList(getCasillasIdentificadoras().keySet());
//	      Collections.sort(keys);
//
//	      Iterator unIterador = keys.iterator();
//
//	      while (unIterador.hasNext()) {
//	         preguntasCasillas
//	            .add(new DParametro((String) unIterador.next(), ""));
//	      }
//	      return null;
//	   }

	   public String getNubePuntosXML() {
	      return nubePuntosXML;
	   }

	   public void setNubePuntosXML(String unaNubePuntosXML) {
	      nubePuntosXML = unaNubePuntosXML;
	   }

//	   public String verificarNubePuntos() {
//
//	      if (preguntasCasillas != null) {
//	         try {
//
//	            StringBuffer builder = new StringBuffer();
//
//	            Iterator it = preguntasCasillas.iterator();
//
//	            while (it.hasNext()) {
//
//	               String unValor = (String) ((DParametro) it.next())
//	                                .getValor();
//
//	               if (unValor != null && !unValor.equals("null")) {
//	                  builder.append(unValor.trim());
//	               }
//	            }
//
//	            DNubePuntosTO unaNubePuntos = new DParserNubePuntos().obtenerNubePuntos(nubePuntosXML);
//
//	            validaNubePuntos = new GeneradorMd5().comparar(builder.toString(), unaNubePuntos.getHash());
//
//	            if (validaNubePuntos) {
//	               administrarMensaje(logger, 0,DMensajeFaces.COD_TIPO_CORRECTO,
//	                                  "La información es válida","La información ingresada es consistente con la nube de puntos.");
//	            } else {
//	               administrarMensaje(logger, 0, DMensajeFaces.COD_TIPO_ERROR,"La nube de puntos no es válida",
//	                                  "La información ingresada no es consistente con la nube de puntos.");
//	            }
//
//	         } catch (IOException unaExcepcion) {
//	            administrarMensaje(logger, 0, IDConstantesNuevaCuenta.COD_TIPO_ERROR, "Error al generar el hash.",
//	                               unaExcepcion.getMessage());
//	         } catch (DExcepcion unaExcepcion) {
//	            administrarMensaje(logger, unaExcepcion.getCodigo(),IDConstantesNuevaCuenta.COD_TIPO_ERROR,
//	                               unaExcepcion.getMessage(), unaExcepcion.getMensajeDetallado());
//	         }
//	      }
//
//	      return null;
//	   }

	   public boolean isValidaNubePuntos() {
	      return validaNubePuntos;
	   }

	   public String getNomFuncionario() {		   
	      try {
			if (getContextoSeguridad().isPersonaUsuarioDIAN()) {
			     nomFuncionario = getContextoSeguridad().getNombreRazonSocialUsuario();
			  }
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	      return nomFuncionario;
	   }

	   public void setValidaNubePuntos(boolean validaNubePuntos) {
	      this.validaNubePuntos = validaNubePuntos;
	   }

	   public void setNomFuncionario(String nomFuncionario) {
	      this.nomFuncionario = nomFuncionario;
	   }

	   public String formalizar() {

	      try {
	         if (numeroDocumento != null) {

	            DCmdAccFormalizarDocumento miComando = (DCmdAccFormalizarDocumento)
	               getAccion("entradasalida.documentos.DCmdAccFormalizarDocumento");
	            miComando.inicializar(numeroDocumento.longValue(), 1,getFormato().getId());
	            miComando.ejecutar();

	            Date fechaTransaccion = miComando.getFechaTransaccion();
	            String literalFecha = DFechaHora.aplicarPatronFecha(fechaTransaccion, "dd-MM-yyyy hh:mm:ss");
	            Object[] misParametros = new Object[] {String.valueOf(numeroDocumento.toString()),literalFecha};
//	            logger.info(IDConstantesNuevaCuenta.COD_TIPO_CORRECTO);

	            validaNubePuntos = false;
	            preguntasCasillas = null;
	            nubePuntosXML = null;

	         } else {
//	            administrarMensaje(logger, IDConstantesWeb.MSG_BUNDLE_EYS,"error_documento_formalizado",
//	                               new Object[] {String.valueOf(numeroDocumento.toString())},
//	                               DMensajeFaces.COD_TIPO_ERROR);
//	            logger.info(IDConstantesNuevaCuenta.COD_TIPO_ERROR+numeroDocumento.toString());
	        	 logger.error("error documento formalizado");
	         }
	      } catch (DExcepcion unaExcepcion) {
//	         administrarMensaje(logger, unaExcepcion.getCodigo(),DMensajeFaces.COD_TIPO_ERROR,
//	                            unaExcepcion.getMessage(),unaExcepcion.getMensajeDetallado());
		     logger.error(unaExcepcion);
	      }

	      return null;
	   }



//	   public static void main(String[] args) {
//
//	      Object objClase = new Prueba();
//	      Object objAtributo = null;
//	      Class unaClase = objClase.getClass();   
//	      
//	      
//
//	      try {
//	         Method unMetodo = unaClase.getMethod("getListaCasillas", new Class[] {});
//	         objAtributo = unMetodo.invoke(objClase, new Object[] {});
//	         Class unaClaseMet = unMetodo.getReturnType();
//
//	         ParameterizedType unTipoParametrizado = (ParameterizedType) unMetodo.getGenericReturnType();
//	         Class unaClaseGenerica = (Class) unTipoParametrizado.getActualTypeArguments()[0];
//
//	         Object objLista = objAtributo;
//	         objAtributo = unaClaseGenerica.newInstance();
//
//	         objLista = new ArrayList();
//	         ((List)objLista).add(objAtributo);
//
//	         unMetodo = unaClase.getMethod("setListaCasillas", new Class[] {unaClaseMet});
//	         unMetodo.invoke(objClase, new Object[] {objLista});
//
//	         logger.info(objAtributo.toString());
//	         logger.info(objLista.toString());
//
//	         unMetodo = unaClase.getMethod("getListaCasillas", new Class[] {});
//	         objAtributo = unMetodo.invoke(objClase, new Object[] {});
//	         unaClaseMet = unMetodo.getReturnType();
//
//	         unTipoParametrizado = (ParameterizedType) unMetodo.getGenericReturnType();
//	         unaClaseGenerica = (Class) unTipoParametrizado.getActualTypeArguments()[0];
//
//	         objAtributo = unaClaseGenerica.newInstance();
//	         logger.info(objAtributo.toString());
//
//
//
//	      } catch (Exception ex) {
//	         ex.printStackTrace();
//	      }
//	   }
	}
