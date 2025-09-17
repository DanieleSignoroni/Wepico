package it.wepico.thip.vendite.offerteCliente.web;

import it.thera.thip.vendite.offerteCliente.web.OffertaClienteRigaPrmDataCollector;
import it.wepico.thip.vendite.offerteCliente.YOffertaClienteRigaPrm;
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

public class YOffertaClienteRigaPrmDataCollector extends OffertaClienteRigaPrmDataCollector {

	@Override
	public int save() {
		if(getCodErrorsForced() != null && getCodErrorsForced().contains(YOrdineVenditaRigaPrm.YW_0000001)) {
			((YOffertaClienteRigaPrm)getBo()).setForzaPrzLstAlt(true);
		}
		return super.save();
	}
}
