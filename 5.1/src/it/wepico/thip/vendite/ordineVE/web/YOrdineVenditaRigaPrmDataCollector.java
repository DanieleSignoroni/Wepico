package it.wepico.thip.vendite.ordineVE.web;

import it.thera.thip.vendite.ordineVE.web.OrdineVenditaRigaPrmDataCollector;
import it.wepico.thip.vendite.ordineVE.YOrdineVenditaRigaPrm;

/**
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 16/09/2025
 * </p>
 */

/*
 * Revisions:
 * Number   Date        Owner    Description
 * 71XXX    16/09/2025  DSSOF3   Prima stesura
 */

public class YOrdineVenditaRigaPrmDataCollector extends OrdineVenditaRigaPrmDataCollector {

	@Override
	public int save() {
		if(getCodErrorsForced() != null && getCodErrorsForced().contains(YOrdineVenditaRigaPrm.YW_0000001)) {
			((YOrdineVenditaRigaPrm)getBo()).setForzaPrzLstAlt(true);
		}
		return super.save();
	}
}
