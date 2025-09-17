package it.wepico.thip.vendite.documentoVE.web;

import it.thera.thip.vendite.documentoVE.web.DocumentoVenditaRigaPrmDataCollector;
import it.wepico.thip.vendite.documentoVE.YDocumentoVenRigaPrm;
import it.wepico.thip.vendite.ordineVE.YOrdineVenditaRigaPrm;

/**
 *
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 17/09/2025
 * </p>
 */

/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72124    17/09/2025  DSSOF3   Prima stesura
 */

public class YDocumentoVenditaRigaPrmDataCollector extends DocumentoVenditaRigaPrmDataCollector {

	@Override
	public int save() {
		if(getCodErrorsForced() != null && getCodErrorsForced().contains(YOrdineVenditaRigaPrm.YW_0000001)) {
			((YDocumentoVenRigaPrm)getBo()).setForzaPrzLstAlt(true);
		}
		return super.save();
	}
}
