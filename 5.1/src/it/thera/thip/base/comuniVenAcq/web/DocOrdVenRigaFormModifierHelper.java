package it.thera.thip.base.comuniVenAcq.web;

import it.thera.thip.base.articolo.*;
import it.thera.thip.base.catalogo.*;
import it.thera.thip.base.cliente.*;
import it.thera.thip.base.comuniVenAcq.*;
import it.thera.thip.vendite.documentoVE.*;

import java.sql.Date;
import java.util.*;

import javax.servlet.http.*;
import javax.servlet.jsp.*;

import com.thera.thermfw.persist.*;
import com.thera.thermfw.web.*;
import com.thera.thermfw.web.servlet.*;
//Fix 1918

/**
 * Contiene le parti comuni ai form modifier di riga di vendita primaria e
 * secondaria.<br>
 *
 * <br><br><b>Copyright (c): Thera SpA</b>
 *
 * @author Enrico Masserdotti 17/02/2003
 *
 * @see OrdineVenditaRigaPrmFormModifier
 * @see OrdineVenditaRigaSecFormModifier
 */
/**
 * Revisions:
 * Number Date        Owner   Description
 *        17/02/2003  ME      Prima stesura
 *        05/05/2003  ME      Ridefinito metodo completawriteFormEndElements
 *        14/05/2003  ME      Inserita form recupero provvigioni agente
 *        19/06/2003  ME      Aggiunto metodo memorizzazioneDatiIniziali
 *        20/06/2003  ME      Modificato metodo memorizzazioneDatiIniziali:
 *                            spostato nelle classi eredi il riferimento a
 *                            GruppoContiCA
 * 01439  14/02/2004  ME      Fix 1439
 * 01505  24/02/2004  ME      Fix 1505
 * 01687  19/03/2004  ME      Aggiunto il campo thChiaveDatiSessione
 *                            nella form del recupero dati articolo
 * 01692  01/04/2004  ME      Aggiunto metodo campoPulsanteSalvaRigheStessoArticolo
 * 01918  09/06/2004  ME      Aggiunto metodo impostaStatoConfigCatalogo
 * 02182  01/07/2004  DZ      Aggiunto campo IdConfigurazione in recuperaDatiVenditaForm.
 * 03045  04/01/2005  ME      Aggiunto metodo impostaArticoloIntestatario
 * 03110  12/01/2005  ME      Aggiunto metodo writeFormCalcoloQuantita
 * 03197  25/01/2005  ME      Modificato metodo writeFormRecuperaProvvigioniAgente
 * 03266  16/02/2005  MN      Modificato il metodo impostaArticoloIntestatario()
 * 03725  05/05/2005  ME      Aggiunto metodo impostaIdRigaCollegata
 * 04003  23/06/2005  ME      Aggiunto campo RifDataPrezzoSconti nella form di
 *                            recupero dati vendita
 * 04348  20/09/2005  MG      Aggiunti campi sconti di testata nella compilazione delle form
 *                            recuperaDatiVendita, recuperaProvvigioniAgente
 *                            (writeFormRecuperaDatiVendita,writeFormRecuperaProvvigioniAgente)
 * 04670  02/12/2005  MN      Gestione Unità Misura con flag Quantità intera.
 * 04800  20/12/2005  ME      Aggiunto metodo isDisabilitaCampiPerCopia
 * 05124  03/03/2006  ME      Modifica alla fix 4800: eliminato il metodo
 *                            isDisabilitaCampiPerCopia in quanto si è deciso
 *                            che in fase di copia i campi articolo, versione e
 *                            configurazione devono SEMPRE essere disabilitati
 * 05145  07/03/2006  ME      Risolto problema di formattazione HTML su articolo
 *                            intestatario.
 * XXXXX  04/04/2006  PM      Corretto il modo in cui viene impostato l'attributo
 *                            thClassName nelle form che servono per recuperare
 *                            i dati della riga.
 * 06165  02/11/2006  DB
 * 06920  19/03/2007  MN      Inserimento nella form del campo GestioneControlloDisp,
 * 08393  10/12/2007  MN      Aggiunto il campo KeyContrattoVendita per il recupero della chiave del contratto vendita
 * 08229  12/11/2007  DZ      impostaArticoloIntestatario: valorizzato campo nascosto
 *                            con il numeratore chiave dell'articolo Fornitore/Cliente per consentire
 *                            l'apertura della finestra di manutenzione articoloFornitore/Cliente
 *                            dal bottone di edit del multisearchform.
 * 08857  10/04/2008  MM      Modificato metodo impostaArticoloIntestatario
 * 11156  21/07/2009  DB
 * 12090  29/04/2010  Mk      Porting IE, CH and Firefox
 * 13211  04/10/2010  OC      Aggiunto campo IdUMSecMagazzino e QuantSecMagazzino nella
 *                            form di recupero dati acquisto
 * 13515  10/12/2010  TF      Aggiunto campi Prezzo e prezzoExtra nella form di recupera provvigioni agente
 * 22086  03/08/2015  Jackal  Aggiunto il campo thKey nella form di recupero
 *                            dati vendita
 * 24189  23/09/2016  ME      Aggiunto campo ChiaveRiga nella form di recupera provvigioni agente
 * 33484  04/05/2021  SZ	  Gestione del listino alternativo del divisione per il recuperazione del prezzo
 * 33664  26/05/2021  SZ 	  Aggiungere il recupero del PrcScontoIntestatario nel riga ridotta.
 * 38150  21/03/2023  YBA     Aggiungere il recupero di campi 
 * 41247  13/02/2024  HG      Aggiungendo input IdZona 
 * 43127  26/08/2024  TA      Aggiungendo input idCategoriaVendita
 */
public class DocOrdVenRigaFormModifierHelper
       extends DocOrdRigaFormModifierHelper {

  /**
   * Costruttore
   */
  public DocOrdVenRigaFormModifierHelper(WebFormModifier fm) {
    super(fm);
  }


  /**
   * Overriding del metodo della super classe.
   */
  protected void writeFormRecuperaDatiArticolo(JspWriter out, String thClassName, String thChiaveDatiSessione)
            throws java.io.IOException {
    super.writeFormRecuperaDatiArticolo(out, thClassName, thChiaveDatiSessione);
    out.println("<input type=\"hidden\" name=\"IdAgente\">");
    out.println("<input type=\"hidden\" name=\"Provvigione1Agente\">");
    out.println("<input type=\"hidden\" name=\"IdSubagente\">");
    out.println("<input type=\"hidden\" name=\"Provvigione1Subagente\">");
    out.println("<input type=\"hidden\" name=\"DataOrdine\">");
    //Fix 33664 Inziio
    out.println("<input type=\"hidden\" name=\"PrcScontoIntestatario\">");
    out.println("<input type=\"hidden\" name=\"PrcScontoModalita\">");
    out.println("<input type=\"hidden\" name=\"IdScontoModalita\">");
    //Fix 33664 Fine
    
    //Fix 38150 inizio
    out.println("<input type=\"hidden\" name=\"IdCommessa\">");
    out.println("<input type=\"hidden\" name=\"IdCentroRicavo\">");
    out.println("<input type=\"hidden\" name=\"IsArticoloKit\">");
    //Fix 38150 fine
    out.println("<input type=\"hidden\" name=\"IdZona\">");//Fix 41247
    out.println("<input type=\"hidden\" name=\"IdCategoriaVendita\">");//Fix 43127
  }


  /**
   * Overriding del metodo della super classe.
   */
  public void inserisceFormNascoste(JspWriter out, ServletEnvironment se)
         throws java.io.IOException {
    super.inserisceFormNascoste(out, se);
    String thClassName = (String)se.getRequest().getAttribute("thClassName");
// Fix XXXXX PM Inizio
    if (thClassName == null || thClassName.equals(""))
        thClassName = BaseServlet.getStringParameter(se.getRequest(), "thClassName");
// Fix XXXXX PM Fine

    out.println("<form name=\"RecuperaDatiVenditaForm\" method=\"post\" style=\"display:none;\">"); //Fix 12090
    writeFormRecuperaDatiVendita(out, thClassName);
    //Fix 22086 - inizio
    writeFormRecuperaDatiVenditaCampiAggiuntivi(out, se);
    //Fix 22086 - fine
    out.println("</form>");

    out.println("<form name=\"RecuperaProvvigioniAgenteForm\" method=\"post\" style=\"display:none;\">"); //Fix 12090
    writeFormRecuperaProvvigioniAgente(out, thClassName);
    out.println("</form>");
  }


  /**
   * Scrive nella JSP la form che conterrà i dati relativi alla vendita.
   * Entra in gioco quando ci sono le condizioni per il calcolo dei dati di
   * vendita:
   * <ul>
   * <li>articolo non nullo
   * <li>quantità u.m. vendita non nulla
   * <li>quantità u.m. primaria non nulla
   * <li>listino non nullo
   * </ul>
   */
  protected void writeFormRecuperaDatiVendita(JspWriter out, String thClassName)
            throws java.io.IOException {
    out.println("<input type=\"hidden\" name=\"IdListino\">");
    out.println("<input type=\"hidden\" name=\"IdCliente\">");
    out.println("<input type=\"hidden\" name=\"IdArticolo\">");
    out.println("<input type=\"hidden\" name=\"IdConfigurazione\">");  //...FIX02182 - DZ
    out.println("<input type=\"hidden\" name=\"IdUMVendita\">");
    out.println("<input type=\"hidden\" name=\"QuantVendita\">");
    out.println("<input type=\"hidden\" name=\"IdModPagamento\">");
    out.println("<input type=\"hidden\" name=\"IdAgente\">");
    out.println("<input type=\"hidden\" name=\"IdSubagente\">");
    out.println("<input type=\"hidden\" name=\"IdUMMagazzino\">");
    out.println("<input type=\"hidden\" name=\"QuantMagazzino\">");
    out.println("<input type=\"hidden\" name=\"IdUMSecMagazzino\">");  //Fix 13211
    out.println("<input type=\"hidden\" name=\"QuantSecMagazzino\">"); //Fix 13211
    out.println("<input type=\"hidden\" name=\"IdValuta\">");
    out.println("<input type=\"hidden\" name=\"DataOrdine\">");
    out.println("<input type=\"hidden\" name=\"DataConsegna\">");
    out.println("<input type=\"hidden\" name=\"TipoRiga\">");
    //Fix 4003 - inizio
    out.println("<input type=\"hidden\" name=\"RifDataPrezzoSconti\">");
    //Fix 4003 - fine
//MG FIX 4348 - inizio
    out.println("<input type=\"hidden\" name=\"PrcScontoIntestatario\">");
    out.println("<input type=\"hidden\" name=\"PrcScontoModalita\">");
    out.println("<input type=\"hidden\" name=\"IdScontoModalita\">");
//MG FIX 4348 - fine
    // fix 11156
    out.println("<input type=\"hidden\" name=\"IdVersione\">");
    out.println("<input type=\"hidden\" name=\"NumeroImballo\" value =\"\">");
    // fine fix 11156
    // Inizio 8393
    out.println("<input type=\"hidden\" name=\"KeyContrattoVendita\">");
    // Fine 8393
    
    out.println("<input type=\"hidden\" name=\"IdDivisione\">");//Fix 33484
    out.println("<input type=\"hidden\" name=\"IdZona\">");//Fix 41247
    out.println("<input type=\"hidden\" name=\"IdCategoriaVendita\">");//Fix 43127
	out.println("<input type=\"hidden\" name=\"thAction\" value=\"DATI_VENDITA\">");
    out.println("<input type=\"hidden\" name=\"thClassName\" value=\"" + thClassName + "\">");
  }


  //Fix 22086 - inizio
  protected void writeFormRecuperaDatiVenditaCampiAggiuntivi(JspWriter out, ServletEnvironment se) throws java.io.IOException {
	  out.println("<input type='hidden' name='thKey'>");
	  //72XXX 
	  out.println("<input type='hidden' name='ForzaRecuperoPrezzoListinoAlternativo'>");
	  //72XXX
  }
  //Fix 22086 - fine


  /**
   * Scrive nella JSP la form che conterrà i dati relativi ad un agente.
   * Entra in gioco quando dalla GUI viene modificato l'agente o il subagente.
   */
  protected void writeFormRecuperaProvvigioniAgente(JspWriter out, String thClassName)
            throws java.io.IOException {
    //Dati per provvigione 1 (recupero dati articolo)
    out.println("<input type=\"hidden\" name=\"Intestatario\">");
    out.println("<input type=\"hidden\" name=\"Divisione\">");
    out.println("<input type=\"hidden\" name=\"IdArticolo\">");
    out.println("<input type=\"hidden\" name=\"IdAgente\">");
    out.println("<input type=\"hidden\" name=\"Provvigione1Agente\">");
    out.println("<input type=\"hidden\" name=\"IdSubagente\">");
    out.println("<input type=\"hidden\" name=\"Provvigione1Subagente\">");
    //Dati per provvigione 2 (recupero dati vendita)
    out.println("<input type=\"hidden\" name=\"IdListino\">");
    out.println("<input type=\"hidden\" name=\"IdUMVendita\">");
    out.println("<input type=\"hidden\" name=\"QuantVendita\">");
    out.println("<input type=\"hidden\" name=\"IdModPagamento\">");
    out.println("<input type=\"hidden\" name=\"DataOrdine\">");
    out.println("<input type=\"hidden\" name=\"DataConsegna\">");
    out.println("<input type=\"hidden\" name=\"IdUMMagazzino\">");
    out.println("<input type=\"hidden\" name=\"QuantMagazzino\">");
    out.println("<input type=\"hidden\" name=\"IdValuta\">");
    //Fix 3197 - inizio
    out.println("<input type=\"hidden\" name=\"IdAgSubag\">");
    out.println("<input type=\"hidden\" name=\"ScontoArt1\">");
    out.println("<input type=\"hidden\" name=\"ScontoArt2\">");
    out.println("<input type=\"hidden\" name=\"Maggiorazione\">");
    out.println("<input type=\"hidden\" name=\"IdSconto\">");
    //Fix 3197 - fine
//MG FIX 4348 - inizio
    out.println("<input type=\"hidden\" name=\"PrcScontoIntestatario\">");
    out.println("<input type=\"hidden\" name=\"PrcScontoModalita\">");
    out.println("<input type=\"hidden\" name=\"IdScontoModalita\">");
//MG FIX 4348 - fine
    out.println("<input type=\"hidden\" name=\"thAction\" value=\"PROVV_AGENTE\">");
    out.println("<input type=\"hidden\" name=\"thClassName\" value=\"" + thClassName + "\">");
//TF FIX 13515 Inizio
    out.println("<input type=\"hidden\" name=\"Prezzo\">");
    out.println("<input type=\"hidden\" name=\"PrezzoExtra\">");
    //Fix 24189 - inizio
    out.println("<input type=\"hidden\" name=\"ChiaveRiga\">");
    //Fix 24189 - fine
//TF FIX 13515 Fine
  }


  public void completawriteFormEndElements(JspWriter out,
                                           ServletEnvironment se,
                                           String idIntestatarioOrdine,
                                           String idValutaOrdine,
                                           String idDivisioneOrdine,
                                           Date dataOrdine)
         throws java.io.IOException {
    super.completawriteFormEndElements(
        out,
        se,
        idIntestatarioOrdine,
        idValutaOrdine,
        idDivisioneOrdine,
        dataOrdine
    );

    out.println(
      "<input type=\"hidden\" " +
      "name=\"thTipoEvasOrdine\" " +
      "value=\""+ getTipoEvasioneOrdine() + "\">"
    );
  }


  /**
   * Consente di memorizzare i dati presi dalla testata
   */
  public void memorizzazioneDatiIniziali(JspWriter out, OrdineTestata testata)
      throws java.io.IOException {
    //Assoggettamento IVA
    AssoggettamentoIVA assoggIVA = testata.getAssoggettamentoIVA();
    String idAssoggIVA =
        (assoggIVA == null) ? "" : assoggIVA.getIdAssoggettamentoIVA();
    String descrAssoggIVA =
        (assoggIVA == null) ? "" : assoggIVA.getDescrizione().getDescrizione();
    out.println(
        "<input type=\"hidden\" " +
        "id=\"MemIdAssoggettamentoIVA\" " +
        "name=\"MemIdAssoggettamentoIVA\" " +
        "value=\"" + idAssoggIVA + "\"/>"
    );
    out.println(
        "<input type=\"hidden\" " +
        "id=\"MemDescrAssoggettamentoIVA\" " +
        "name=\"MemDescrAssoggettamentoIVA\" " +
        "value=\"" + descrAssoggIVA + "\"/>"
    );

    //Provenienza prezzo (valore di default)
    out.println(
        "<input type=\"hidden\" " +
        "id=\"MemProvenienzaPrezzo\" " +
        "name=\"MemProvenienzaPrezzo\" " +
        "value=\"" + new Character(TipoRigaRicerca.GENERICO).toString() + "\"/>"
    );

    //Riferimento UM prezzo (valore di default)
    out.println(
        "<input type=\"hidden\" " +
        "id=\"MemRiferimentoUMPrezzo\" " +
        "name=\"MemRiferimentoUMPrezzo\" " +
        "value=\"" + new Character(RiferimentoUmPrezzo.VENDITA).toString() + "\"/>"
    );
  }


  /**
   * Scrive nella JSP il campo che è in grado di capire se è stato premuto il
   * pulsante 'Salva' nella JSP che consente di scegliere se visualizzare
   * le righe con lo stesso articolo o se salvare la riga attuale.
   */
  protected void campoPulsanteSalvaRigheStessoArticolo(JspWriter out)
            throws java.io.IOException {
    out.println(
        "<input type=\"hidden\" " +
        "id=\"PulsanteSalvaRigheStessoArticolo\" " +
        "name=\"PulsanteSalvaRigheStessoArticolo\" " +
        "value=\"" + new Character(Column.FALSE_CHAR).toString() + "\"/>"
    );
  }
  // Inizio 6920
  protected void campoGestioneControlloDisp(JspWriter out)
    throws java.io.IOException {
    out.println(
    "<input type=\"hidden\" " +
    "id=\"GestioneControlloDisp\" " +
    "name=\"GestioneControlloDisp\" " +
    "value=\"" + new Character(Column.FALSE_CHAR).toString() + "\"/>"
    );
  }

  // Fine 6920

  //Fix 1918 - inizio
  /**
   * Consente di impostare lo stato di visualizzazione della configurazione in
   * base al catalogo.
   * Se il catalog è specificato e ad esso è associata una configurazione,
   * quest'ultima non può essere cambiata nella riga e quindi deve essere
   * visualizzata read only.
   */
  public void impostaStatoConfigCatalogo(JspWriter out, CatalEsterno catal)
         throws java.io.IOException {
  }
  //Fix 1918 - fine


  //Fix 3045 - inizio
  /**
   * Consente di impostare i dati relativi all'articolo intestatario.
   * E' necessario nel caso in cui viene acceso il check di visualizzazione del
   * multisearch dell'articolo intestatario.
   * Da ridefinire negli eredi.
   */
  public void impostaArticoloIntestatario(JspWriter out, DocumentoOrdineRiga riga) throws java.io.IOException {
    /**
     * @todo
     * Se il giro dell'articolo intestatario devesse essere implementato in un
     * futuro anche per le righe secondarie basterebbe trasferire qui il codice
     * implementato nelle classi eredi delle righe primarie (come ad es.
     * DocOrdVenRigaPrmFormModifierHelper)
     */
    //Inizio 3266
    ArticoloCliente artCli  = (ArticoloCliente)riga.getArticoloIntestatario();
    out.println("<script language=\"Javascript1.2\">");
    out.println("enableSearchComponent(\"RArticoloIntestatario\", false, false);");
    if (artCli != null ) {
      String idArtCliente = artCli.getArticoloPerCliente();
      Integer idNumeratoreArtInt = artCli.getIdArticoloCliente(); //...FIX08229 - DZ
      if (idArtCliente == null){
         idArtCliente = "";
      }
      //Fix 5145 - inizio
      else {
      	idArtCliente = WebElement.formatStringForHTML(idArtCliente);
      }
      //Fix 5145 - fine
      out.println("eval(\"document.forms[0].\" + idFromName[\"IdArticoloIntestatario\"]).value = \"" + idArtCliente + "\";");
      out.println("if (typeof(document.forms[0].IdNumeratoreArtIntestField)!='undefined')"); //...FIX08229 - DZ
      out.println("  eval(\"document.forms[0].IdNumeratoreArtIntestField\").value = \"" + idNumeratoreArtInt + "\";"); //...FIX08229 - DZ
      if (riga.getSpecializzazioneRiga() == riga.RIGA_PRIMARIA && riga.getTipoRiga() != TipoRiga.SPESE_MOV_VALORE)
        // fix 6165
        // Fix 08857 inizio
        //out.println("eval(\"document.forms[0].\" + idFromName[\"RArticoloIntestatario.Descrizione.Descrizione\"]).value = '" + WebElement.formatStringForHTML(artCli.getArticolo().getDescrizioneArticoloNLS().getDescrizione()) + "';");
        out.println("eval(\"document.forms[0].\" + idFromName[\"RArticoloIntestatario.Descrizione.Descrizione\"]).value = '" + WebElement.formatStringForHTML(artCli.getDescrizioneEst().getDescrizione()) + "';");
        // Fix 08857 fine
        //out.println("eval(\"document.forms[0].\" + idFromName[\"RArticoloIntestatario.Descrizione.Descrizione\"]).value = \"" + artCli.getArticolo().getDescrizioneArticoloNLS().getDescrizione() + "\";");
        // fine fix 6165
    }
    out.println("</script>");
    //Fine 3266
  }
  //Fix 3045 - fine


  //Fix 3110 - inizio
  /**
   * Ridefinizione
   */
  protected void writeFormCalcoloQuantita(JspWriter out, String thClassName)
            throws java.io.IOException {
    out.println("<input type=\"hidden\" name=\"IdModPagamento\">");
    out.println("<input type=\"hidden\" name=\"IdAgente\">");
    out.println("<input type=\"hidden\" name=\"IdSubagente\">");
    // Inizio 4670
    out.println("<input type=\"hidden\" name=\"Dominio\" value=\"V\">");
    // Fine 4670
    super.writeFormCalcoloQuantita(out, thClassName);
  }
  //Fix 3110 - fine


  //Fix 3725 - inizio
  public void impostaIdRigaCollegata(JspWriter out, DocumentoOrdineRiga riga) throws java.io.IOException {
    out.println("<script language=\"Javascript1.2\">");
    out.println("var idRigaCollegata = " + riga.getIdRigaCollegata());
    out.println("</script>");
  }
  //Fix 3725 - fine

  // Inizio 8393
  public void impostaKeyContrattoVendita(JspWriter out, DocumentoVenditaRiga riga) throws java.io.IOException {

  }

  // Fine 8393

}
