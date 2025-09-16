package it.wepico.thip.base.comuniVenAcq.web;

import it.thera.thip.base.comuniVenAcq.web.CondizioniDiVenditaWeb;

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

public class YCondizioniDiVenditaWeb extends CondizioniDiVenditaWeb {

	protected boolean iAvvisaPrezzoListinoAlt;

	public YCondizioniDiVenditaWeb() {
		setAvvisaPrezzoListinoAlt(false);
	}

	public boolean isAvvisaPrezzoListinoAlt() {
		return iAvvisaPrezzoListinoAlt;
	}

	public void setAvvisaPrezzoListinoAlt(boolean iAvvisaPrezzoListinoAlt) {
		this.iAvvisaPrezzoListinoAlt = iAvvisaPrezzoListinoAlt;
	}

}
