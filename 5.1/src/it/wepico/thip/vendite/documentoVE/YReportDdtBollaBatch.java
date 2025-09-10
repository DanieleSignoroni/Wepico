package it.wepico.thip.vendite.documentoVE;

import java.util.Vector;

import it.thera.thip.cs.ColonneFiltri;
import it.thera.thip.vendite.documentoVE.ReportDdtBollaBatch;

/**
 *
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 10/09/2025
 * </p>
 */

/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72XXX    10/09/2025  DSSOF3   Prima stesura
 */

public class YReportDdtBollaBatch extends ReportDdtBollaBatch {
	
	protected Integer iTotalePezzi;
	
	public Integer getTotalePezzi() {
		return iTotalePezzi;
	}

	public void setTotalePezzi(Integer iTotalePezzi) {
		this.iTotalePezzi = iTotalePezzi;
	}

	/**
	 * Aggiungere filtro su cliente destinatario.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	protected void riempiCondizioniFiltroPers(Vector condiz) {
		super.riempiCondizioniFiltroPers(condiz);
		ColonneFiltri cfPers1 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","ClienteDestinatario","ClienteVendita","RagioneSociale", true);
		condiz.add(cfPers1);
	}
}