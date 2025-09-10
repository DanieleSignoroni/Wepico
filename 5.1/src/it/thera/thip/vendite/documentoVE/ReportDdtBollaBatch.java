package it.thera.thip.vendite.documentoVE;

import java.io.File;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

import com.thera.thermfw.base.*;
import com.thera.thermfw.batch.*;
import com.thera.thermfw.common.*;
import com.thera.thermfw.persist.*;
import com.thera.thermfw.security.*;
import com.thera.thermfw.type.DateType;
import com.thera.thermfw.log.LogTask;
import com.thera.thermfw.cbs.*;

import it.thera.thip.base.articolo.*;
import it.thera.thip.base.azienda.Azienda;
import it.thera.thip.base.azienda.AziendaEstesa;
import it.thera.thip.base.azienda.AziendaPrimrose;
import it.thera.thip.base.catalogo.CatalEsternoRicerca;
import it.thera.thip.base.cliente.*;
import it.thera.thip.base.comuniVenAcq.*;
import it.thera.thip.base.comuniVenAcq.web.ServletGestioneDocumento;
import it.thera.thip.base.documenti.*;
import it.thera.thip.base.documentoDgt.*;
import it.thera.thip.base.ecommerce.*;
import it.thera.thip.base.fornitore.FornitoreAcquisto;
import it.thera.thip.base.generale.*;
import it.thera.thip.base.partner.*;
import it.thera.thip.cs.*;
import it.thera.thip.datiTecnici.configuratore.Configurazione;
import it.thera.thip.magazzino.generalemag.PersDatiMagazzino;
import it.thera.thip.magazzino.matricole.StoricoMatricola;
import it.thera.thip.magazzino.saldi.GestoreSaldi;
import it.thera.thip.servizi.anagraficiBase.AnagraficaBeni;
import it.thera.thip.servizi.anagraficiBase.AnagraficaBeniPO;
import it.thera.thip.servizi.ordsrv.OrdineServizio;
import it.thera.thip.vendite.generaleVE.*;
import it.thera.thip.vendite.ordineVE.*;
import it.thera.thip.magazzino.chiusure.CalendarioFiscale;
import it.thera.thip.magazzino.chiusure.PeriodoCalFiscale;


/**
 * ReportDdtBollaBatch extends ElaboratePrintRunnable.
 * <br></br><b>Copyright (C) : Thera S.p.A.</b>
 * @author Wizard - LP 08/11/2002 at 14:38:09
 */
/* Revision:
 * Fix #    Date          Owner      Description
 *          07/11/2002    Wizard     Codice generato da Wizard.
 *          04/02/2003    LP         Aggiunto gestione commenti, wf e descrizioni in lingua per i commenti e per tutte le descrizioni degli oggetti.
 *          15/09/2003    LP         Spostata commit alla fine di ogni file.
 *          24/09/2003    MarioSac   Modificato riempiReportDdtBollaTestata in modo che se la causale di trasporto manca uso quella della causale di testata
 * 01170    10/12/2003    LP         Spostato creazione testataBolla
 * 01240    12/01/2004    DZ         In riempiReportDdtBollaRiga quando è prevista la gestione del PrezzoExtra da PersDatiVen deve essere sommato al prezzo standard.
 * 01237    13/01/2004    DZ         In riempiReportBollaEntrataVERiga se desArticolo su Articolo (1) e desArticolo su rigaDOc (2) sono uguali, stampare desArticolo(1) in lingua, se son diversi stampare desArticolo(2).
 * 01359    02/02/2004    DB         Stampa e Ristampa anche con col_magazzino = '1' (da rieseguire).
 * 01418    11/02/2004    LP         Aggiunto default per data e ora inizio trasporto.
 * 01466    18/02/2004    LP         Corretto gestione del campo ragioneSocialeDen.
 * 01483    20/02/2004    LP         Tolto generazione del report nel caso in cui il documento non abbia righe.
 * 01509    25/02/2004    LP         Aggiunto impostzione descrizioneNazioneDen.
 * 01541    01/03/2004    LP         Corretto NullPointer sui campi PesoLordo e PesoNetto.
 * 01582    09/03/2004    LP         Corretto impostazione campi data/ora inizio trasporto.
 * 01634    16/03/2004    LP         Aggiunto tabbed per il destinatario e modificata la classe di conseguenza per gestire le varie impostazioni del destinatario.
 * 01747    31/03/2004    DB         Ripristinato reperimento causale trasporto persa con la fix 01634
 * 01818    14/04/2004    LP         Corretto reperimento delle descrizioni inerenti ai multisearch presenti nel tabbed spedizioni. Nel caso in cui vengano inseriti solo i codici delle ricerche non venivano lette correttamente le descrizioni e quindi non comparivano nelle stampe.
 * 01833    15/04/2004    LP         Corretto reperimento capDestinatario
 * 01860    15/04/2004    LP         Utilizzato metodo getRigheOrdinate() al posto di getRighe()
 * EXP_OB   08/01/2004    EP         Esportazione PDF in Omnibusiness
 * 01935    07/05/2004    LP         Modificato reperimento CodConfig e UmPrm + qtaPrm
 * 02026    24/05/2004    LP         Aggiunto riempimento attributi sui totali del documento e corretto il salvataggio dell'availableReport che veniva fatto per ogni documento.
 * 02030    24/05/2004    LP         Aggiunto reperimento importo riga
 * 02059    01/06/2004    LP         Non stampo il DDT se la convalida del documento non è andata a buon fine.
 * 02187    30/06/2004    MG         Gestione stampa bolla con numero bolla preimpostato sul documento
 * 02267    30/06/2004    MG         Gestione dati anagrafico sostitutivo per il cliente
 * 02298    28/07/2004    MG         Correzione errore in FillClienteDestinatario
 * 02344    30/08/2004    MG         Aggiunta chiamata a regressione del documento nel caso in cui la convalida non è andata a buon fine
 * 02415    13/09/2004    MG         Correzione cliente destinatario (non lo riporta correttamente nel caso di stampa da batch)
 * 02447    16/09/2004    DZ         Se su ModSped/ModConsegna/AspettoEster/CausaleTrasp è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella anziché quella in lingua.
 * 02457    20/09/2004    MG         forzato reset del numero bolla nel caso in cui la regressione è andata male
 * 02464    23/09/2004    DZ         caricaDatiRiga: se rigaPrm, valorizzato articolo e fornitore da catalEsterno.
 * 02693    22/10/2004    MG         modifica createReport propedeutica per personalizzazioni
 * 02783    08/11/2004    MG         controllo su ununicitaà numero bolla assegnato
 * 02831    22/11/2004    MG         aggiunta gestione attributi  iNumOrdClifor, iDataOrdClifor
 * 02831    22/11/2004    MG         aggiunta gestione attributi  iNumOrdClifor, iDataOrdClifor
 * 02917    03/12/2004    EP         Migliorie esportazione PDF in tabella DOC_PDF
 * 03039    23/12/2004    EP         Aggiunta gestione tabella DOC_PDF
 * 03044    27/12/  04    MN         Settati in riga bolla i seguuenti attributi, codiceArtCliente e relativa descrizione.
 * 03046    27/12/  04    MG         Correzione a controllaProgressivo
 * 03145    19/01/2005    FCrosa     Modificato metodo riempiReportDdtBollaRiga()
 * 03188    21/01/2005    MG         Nuova gestione commenti
 * 03454    30/03/2005    LP         Correzioni 2.0
 * 03497    04/04/2005    MG         Migraz. 3322 a Thip 2.0 (Gestione righe lotto)
 * 03519    05/04/2005    MG         Migraz. FIX 3374 a Thip2.0(Aggiunti metodi per implementare le personalizzazioni sul riempimeto testate e righe
 *                                   (EP FIX 3330)
 * 03581    12/04/2005    MG         Tolta registraz.in tabella delle righe di tipo merce con attivo falg merce a valore
 * 03582    12/04/2005    MG         In caso di convalida terminata con errore non si ripristina più il numero progressivo, ma rimane assegnato il progressivo corrente per essere riutilizzato in un successivo tentativo di stampa
 * 03737    10/05/2005    ME         Modificata gestione di stampa commenti per evitare inutili accessi a database
 * 03825    25/05/2005    MG         Corretto metodo controllaProgressivo
 * 03885    06/06/2005    MG         Aggiunti gestione partita iva/codice fiscale intestatario/destinatario
 * 03210    28/02/2005    IT         Cambiata estensione per attivazione DocDgt e SSD
 *                                   Aggiunta COLONNA "ID_BARCODE"
 * 04094    08/07/2005    BP         Aggiunti metodi getDocumentoVendita(),riportaSpedSuDoc() per gancio a personalizzazione Stabila;;
 * 04268    05/09/2005    IT         Corretto errore signature riempiReportDdtBollaTestata(..)
 * 04315    14/09/2005    MG         Corretto compilazione campo descrizione estesa dell'articolo sulla riga
 * 04324    15/09/2005    EP         Gestione Saldo automatico
 * 04560    25/10/2005    PM         (Riportata modifica fatta da Graziano) Spostata la gestione saldo automatico nella convalida e regressione del documento
 * 0465     18/11/2005    DB         Non devono essere stampati i documenti impegnati in proposta evasione
 * 04809    22/12/2005    MG         La ragione sociale del cliente è comprensiva di ragione sociale 2 anche se il destinatario è un indirizzo
 * 04871    10/01/2006    PM         Modifiche per facilitare le personlizzazioni
 * 04883    13/01/2006    ME         Passata data fattura anzichè data documento nel riempimento dei dati del report
 * 05034    16/02/2006    MG         Correzione utilizzo data per reperire i dati anagrafici validi del cliente;
 * 05055    22/02/2006    PM         Se è attiva la generazione del pdf per Omibusiness la dimensione del file di stampa per l'interfacciamento a Cristal cresce ad ogni pdf creato
 * 05416    16/05/2006    MG         corretto null pointer exception in fillDestinatario
 * 05987    10/10/2006    GMA        Modifica delle colonne Filtro NumeroDocumento e NumeroBolla e del metodo impostaFiltroNumeroDataDoc
 * 06177    06/11/2006    ME         Aggiunta gestione matricole
 * 06190    08/11/2006    ME         Modificati nomi costanti di PersDatiMagazzino
 * 06411    16/01/2007    LP         Aggiunto gestione filtri per esclusione
 * 06642    30/01/2007    GScarta    risolto problema OutOfMemory su stampa di massa per alcune centinaia di DDT
 * 06805    05/03/2007    LP         Aggiunto gestione campo DescrizioneArtClifor sulla riga della bolla
 * 06816    06/03/2007    LP         Corretto reperimento descrizioni in lingua per ModSped/ModConsegna/AspettoEster/CausaleTrasp
 * 06562    07/03/2007    FATTOUMA   add filter in subagente ,Segnalazione : 2006-VEN-001269
 * 06916    15/03/2007    DB
 * 06980    23/03/2007    PM         Correzioni oracle
 * 07022    30/03/2007    MG         Aggiunta informazioni relative al bene
 * 07022    30/03/2007    MG         Aggiunta informazioni relative al bene
 * 07411    31/05/2007    MG         Modifica informazioni relative al bene per le righe secondarie
 * 07559    03/07/2007    MN         I campi rif commessa cli, num bolla trasf, e data bolla trasf vengono scritti nella tabella RPT.
 * 07663    20/07/2007    MN         Gestione del tipo riga doc. SERVIZIO_CANONE.
 * 07680    02/08/  07    MN         Allineamento stampa lla gestione servizi/noleggi
 * 07987    08/10/  07    PM         Migliorata messagistica di errore: se ci sono errori il batch quando termina segnala "Completato con errore" invece di "Completato correttamente"
 * 08723    21/02/2008    Loueib     Definito attributo iTipoDestinatario per la modalità con cui viene scelta la destinazione
 * 08920    04/04/2008    EP         Gscarta:Modificato reperimento dei documenti coinvolti nella stampa
 *                                   Introdotta maggior diagnostica e migliorata gestione del ripristino numeratore.
 *                                   Corretto errore nell'iterazione ErrorMessage.
 *                                   Introdotta variabile di istanza isCompletatoConWarning per segnalare eventuali warnings utilizzati nelle personalizzazioni.
 * 09478    04/07/2008    MG         Aggiunti dati identificativi ordine in riga rpt riferimento ordine
 * 09786    17/09/2008    DBot       Aggiunta la gestione dei "null" nelle condizioni di filtro
 * 09846    01/10/2008    MG         Cambiata modalità recupero della descrizione estesa dell'articolo
 * 10728    16/04/2009    MG         Dich. intento ripresa da cliente di fatturazione
 * 10972    12/ 6/2009    Ryo        Sostituito getFrameworkLocaleString() con getCompanyDefaultLocale()
 * 11267    04/09/2009    RH         Aggiunto SchedaDiTrasporto
 * 11173    30/07/2009    MBR        valorizza il campo codice articolo per le righe di tipo lotto
 * 11265    07/09/2009    MG         Aggiunta gestione dati scheda trasporto
 * 11307    15/09/2009    MBR        valorizza il campo data scadenza lotto per le righe di tipo lotto
 * 11723    03/12/2009    RH         Check BloccoEvasione
 * 11553    22/10/2009    MG         Aggiunta stp. dett. configurazione
 * 12046    26/01/2010    MG         Escluse da elaborazione le righe secondarie in stato annullato
 * 12508    20/04/2010    DBot       Modificata gestione pesi (blocco ricalcolo su documento)
 * 13110    30/08/2010    DBot       Introdotto Volume
 * 12808    22/06/2010    DBot       Aggiunta la gestione trasporti
 * 12965    29/07/2010    AYM        cambiamento della rpt display(fare in mode che il telefone e l'email siano stampate sulla tessa riga)
 * 13863    02/03/2011    IElouni    Aggiungere la rimozione di 'SchedaDiTrasporti' in caso di regressione
 * 14931    30/08/2011    DBot       Aggiunta gestione ricalcolo peso lordo per ceramiche
 * 14762    22/07/2011    Linda      Gestione della stampa massiva in lingua dell DTT
 * 14723    20/10/2011    Mekki      Aggiungere un controllo non bloccante in movimentazione delle configurazioni temporanee per gli utenti abilitati alla forzatura
 * 14727    21/07/2011    RA         Add gestione DescrizioneExtArticolo
 * 15251    07/11/2011    PM         Se il controllo fido è fatto sul cliente di fatturazione il controllo evasione
                                     documento viene fatto prima sul cliente di fatturazione e poi sul cliente intestatario
 * 15475    05/01/2012    IE         Recuperare Identita per documento digitale
 * 15651    13/02/2012    TF         Valorizza del campo SCONTI_STR correttamente.
 * 16001    05/04/2012    RA         Aggiunta gestione trasporti per stampa multipla
 * 16198    20/04/2012    Linda      Modifica il metodo creaAvailableReport()
 * 18361    09/08/2012    PM         Modifica tecnica per evitare problemi di outofmemory quando il documento che evade un ordine ha molte righe.
 * 18579    08/10/2013    PM         Annullamento fix 18361
 * 18562    08/11/2013    Ichrak     Annullamento fix 18579
 * 19346    24/02/2014    Ichrak     Agguinto i campi RAnnoOff e RNumeroOff
 * 19204    10/02/2014    CO         Modificato il metodo createReportInternal
 * 19744    07/05/2014    RA         Corretto gestione DescrizioneExtArticolo per caso di stampa InLingua
 * 20089    04/07/2014    Linda      Gestire l'attributo IdSottoSerieBolla.
 * 17495    26/02/2013    Linda      Nella stampa ddt e nella stampa bem il controllo sul numero bolla deve tenere in considerazione anche il tipo documento (BEM o DDT)
 * 19639    30/04/2014    LTB        Agguinto la stampa multipla in griglia
 * 18448    27/09/2013    Linda      Aggiunti ganci per agevolare personalizzazioni.
 * 18712    13/11/2013    Linda      Aggiunti il metodo checkPeriodoFiscaleChiuso(): impossibile applicare o stornare un movimento se il periodo fiscale è chiuso.
 * 20592/20672 31/10/2014 Ichrak     Agguinto Identita  e chiaveEntita nel generaDocumenti
 * 21144    13/03/2015    AYM        Agguinto il Gestione di  tipoBene.
 * 21053    18/02/2015    DZ         gestione entità associate stampa multipla
 * 21388    22/04/2015    OC         set i campi DataBolla e NumeroBolla nel caso di ristampa
 * 21947    10/07/2015    OCH        Aggiunti ordinamenti data e numero bolla
 * 21492    08/10/2015    Linda      Modificato metodo createReportInternal().
 * 23171    10/03/2016    RA         Rendi attributi entity e task non static per la gestione di commenti
 * 23548    11/05/2016    OCH        Aggiunti check
 * 23645    25/05/2016    RA         Aggiunto gestione indirizzo2
 * 23545    12/05/2016    AYM        Fix anticipato 23544.Aggiunto la gestione di accorpamento .  
 * 23367    04/07/2016    Jackal     Introdotto controllo di sicurezza nel 
 *                                   metodo getStringaMatricole 
 * 23880    08/07/2016    DB         Gestione "assolvi ..."
 * 25073    02/03/2017    PM         Gestione della nuovo modo di gestire la dichirazione d'intento.
 * 24614    01/03/2017    AYM        disattiva l'IC nella regressione documento vendita in caso di Triangolazione. 
 * 24719    15/03/2017    Linda      Aggiunto la gestione del raggruppamento delle bolle.
 * 25922    14/06/2017    Linda      Riporta lo stato del flag RicalcolaPesiEVolume prima di eseguire la stampa bolla.
 * 25972    19/06/2017    Linda      Assegnazione del valore dell'attributo "DataInizioTrasporto" all'interno del documento nel caso di stampa DDT dal menu.
 * 26807    24/01/2018    Linda      Revisione Fix 24719.
 * 27098    08/03/2018    Linda      Riga con articolo kit non gestito a magazzino 
 *                                   che non ha righe secondarie o sono tutte anullate deve terminare con errore, e revisione Fix 24719.
 * 27148    22/03/2018    Linda      Varie modifiche per la fattura elett.
 * 27284    18/04/2018    LTB        Registrata gli errori nel documento ecommerce
 * 27630    26/06/2018    MBH        Alla ristampa lo stato bolla deve passare a Eseguito.
 * 28124    23/10/2018    Jackal     Aggiunti ganci per poter personalizzare messaggistica
 * 28196    07/11/2018    MBH        Aggiungere nel log del batch stampa DDT la query applicato. 
 * 28511    04/01/2019    LTB        Aggiungere il tipoBolla nella ricerca dei documento legati
 * 28188    10/12/2018    LTB        Aggiungere la gestione di beni deteriorabili 
 * 28691    30/01/2019    LTB        Aggiungere il test sul commessa nel metodo testCigCup nel rottura accorpamento DDT
 * 28846    13/02/2019    Jackal     Aggiunti ganci per personalizzazioni
 * 29121	03/04/2019	  SZ		 Elimina la ripetitività del ordinamento scelto	
 * 29239    19/04/2019    MBH        Scrivere la riga commento "riferimento Doc" solo se l'accorpamento DDT è attivo
 * 29775	02/09/2019	  SZ		 In caso di stampa singola di una fattura accompagnatoria di un solo documento non deve comparire la stringa  Documento numDoc del dataDoc.
 * 29803    05/09/2019    SZ         Sistemare errore in caso di AS400
 * 29917    10/10/2019    MN         Cambiamento di chiave in gestioneEntitaAssociate
 * 30719    14/02/2020    SZ		 Cancellata testata é riga Ddt se la convalida va in errore.
 * 30984 	06/04/2020    SBR 	     Cambiare in metodo createReportInternal()
 * 31084    17/04/2020    MBH        Stampa GRD Good Received Declareation (DICHIARAZIONE RICEVUTA MERCE) 
 * 31387    12/06/2020    MBH        Complemento del fix 31084 
 * 31483    29/06/2020    MBH        Aggiunta MailAzienda e la condizione se la nazione del cliente è membro cee
 * 31477    29/06/2020    SZ		 Aggiunta possibilità di rottura su Ritenuta Acconto
 * 31361    15/06/2020    LTB        Aggiungere nuove colonne per tracciare informazioni necessarie per la conservazione sostitutiva DDT. 
 * 32011    12/10/2020    LTB        Aggiornare i dati infosBatch in DDT testata nel azione ristampa già collegata 
 * 32937    12/02/2021    SZ		 Aggiornare il DDt nel caso di restampa collegata.
 * 33089    25/03/2021    MN         Aggiornare BarcodeGRD in stampe massive di DDT
 * 33195    23/03/2021    LTB        Aggiungere la gestione dello sconto finale fattura	
 * 33694    28/05/2021    YBA        Modificare nel getStringaMatricole(...) 
 * 33992    23/07/2021    SZ		 Aggiungere la gestione Origine Preferenziale
 * 34036    26/07/2021    YBA        Aggiungere le metodi caricaAltriDatiTestata E caricaAltriDatiRiga
 * 34155    24/08/2021    SZ		 Usa il anagrafica valide al date della stampa
 * 34357    28/09/2021    PM		 se un documento di vendita ha due righe con lo stesso articolo non si riesce a stampare la bolla
 * 34348    01/10/2021    Jackal     Aggiunti ganci per personalizzazioni
 * 34452    14/10/2021    YBA        Aggiunta di nuove colonne CAP_DEN,R_NAZIONE_DEN,R_PROVINCIA_DEN 
 * 34589    04/11/2021    YBA        Aggiungere la possibilita (secondo un paramPers) di: Se la descrizione estesa della riga è vuota il sistema non deve recuperare quella dell'articolo cliente dell'articolo.
 * 34981    06/01/2022    MN         Corretto il visualizzazione documenti digitali da visualizza dgt in caso di ristampa ReportDdtBollaBatch.java e ristampa già collegati DDT.
 * 35286    18/02/2022    YBA        Corretto se indicato una descrizione causale di trasporto questa deve essere riportata anche se non ha indicato la causale trasporto. Lo stesso vale per  aspetto esteriore, modalità consegna, modalità spedizione
 * 36008    06/06/2022    YBA        salva il valore del flag SttRicPVPrimaStpBolla in caso !isStampaSingola 
 * 36119    22/06/2022    YBA        lo stato invio avvisi di spedizione non deve venire modificato si ristampa un ddt già collegato a magazzino
 * 37058    16/11/2022    YBA        Modifcare il metodo riempiDDTRiga
 * 37767    06/02/2023    MR	     Corretto il valore del campo StringaRisUtente2 Nella stampa bolla vendite sulla tabella RPT_DDTBOL_TES.
 * 37772    17/02/2023    Bsondes    Aggiungere il metodo checkBeneLocazione().
 * 37720    08/03/2023    MN         modificare iChiaviEntitaPerFattura con getChiaviEntitaPerFattura()
 * 38479    20/06/2023    MN         Alla Batch Log , oltre al numero complessivo di documenti SSD generati, venisse indicato anche 
 * 							         un elenco dei codici docSSD/Dgt che sono stati creati/modificati
 * 38184    27/06/2023    MN         Aggiunta fillDatiClienteDestSSD()									 
 * 40413	07/12/2023    MBH        evitare nullPointerException nel metodo getCausaleContabile
 * 40892	08/01/2024    TA         Non devono essere considerati i DV in stato sospeso. 
 * 40943	12/01/2024    TA         Aggiungere i colonni nella orderBy. 									 						 										 
 * 40762    05/01/2024    RA		 Usa free del cursore invece del close									 
 * 41027    25/01/2024    KD         Aggiunte nuove colonne    
 * 41371	16/02/2024    TA         Corretto mancato trasferimento commenti da documento a testata bolla in caso di stampa singola.
 * 42706    09/07/2024    SZ		  Dalla stampa del DDT sono cambiate le condizione del documento,  per convalidarlo è necessario stampare nuovamente la bolla.							 						 
 * 42335    17/05/2024    KD         Nelle tabelle rpt della stampa DDT i dati economici devono essere cancellati in caso di DDT accorpati
 * 44022	02/12/2024	  TJ		 Aggiungi campi immagine piccola/media/grande
 * 44475    09/01/2025    SZ 		 Tolta registraz.in tabella delle righe di tipo merce con attivo falg merce a valore
 * 44468    13/01/2025    SBR     	 Migliorata gestione anomalie in casi particolari							 						 
*/
//public class ReportDdtBollaBatch extends ElaboratePrintRunnable implements Authorizable {
public class ReportDdtBollaBatch extends ThipElaboratePrintRunnable implements Authorizable {

// MG FIX 2831
// MG FIX 3582: attenzione al case sensitive di Tomcat 5
// public static final String FILE_PROPERTIES = "it.thera.thip.vendite.DocumentoVE.resources.DDTConsegna";
   public static final String FILE_PROPERTIES = "it.thera.thip.vendite.documentoVE.resources.DDTConsegna";
// MG FIX 3582
   // nel campo TIPO_RIGA_REPORT viene forzato il valore di TIPO_RIGA_COMMENTO per gestire
   // le righe che riportano il riferimento all'ordine; per righe di bolla "normali" nel campo
   // TIPO_RIGA_REPORT viene riportato invece il tipo di riga del documento (valori '1','2','3','4').
   public static final String DOCVEN_SDT_VIEW_NAME = SystemParam.getSchema("THIP") + "DOCVEN_SDT_V01";//Fix 24719

   //32011 inizio
   protected static final String UPD_DDT_TES =
		   "UPDATE " + DdtTesTM.TABLE_NAME + 
		   " SET " + DdtTesTM.BATCH_JOB_ID + " = ? , " + 
				   DdtTesTM.ATV_DGT   + " = ? , " + 
				   DdtTesTM.DATA_ULT_STP   + " = ? , " + 
				   DdtTesTM.R_TIPO_REPORT  + " = ? , " + 
				   DdtTesTM.R_TIPO_DOC_DGT  + " = ? " +
		   " WHERE " + DdtTesTM.ID_AZIENDA + " = ? AND " + DdtTesTM.ID_ANNO_DDT + " = ? AND " + DdtTesTM.ID_NUMERO_DDT + " = ? AND " + DdtTesTM.TIPO_DDT + " = ?";
   public static final CachedStatement cUpdateDDTTes = new CachedStatement(UPD_DDT_TES);
   //32011 fine
   
   /**
    * Ordine di vendita
    */
   protected OrdineVendita ordVenTes = null;
// MG FIX 2831

// Fix 08723 Inizio
   /** Tipo indirizzo del destinatario della vendita. */
   private char iTipoDestinatario = TipoDestinatario.NUMERO_INDIRIZZO;
// Fix 08723 Fine

   /**
    * Componente per l'ordinamento.
    */
   public CondizioniOrdinamento condizioniOrderBy;

   /**
    * Componente per i filtri.
    */
   public CondizioniFiltri condizioniWhere;

   /**
    * Oggetto di tipo AvailableReport.
    */
   protected AvailableReport availableReport;

   /**
    * AvailableReport della stampa GRD.
    */
   protected AvailableReport availableReportGRD;//31084
   
   /**
    * 31084 esisteReportGRD : permette di sapere se è stato inserito almeno una testata con StampaGRD attivo.
    */
   protected boolean esisteReportGRD = false;//31084
   
   /**
    * Oggetto di tipo ReportDdtBollaTestata.
    */
   protected ReportDdtBollaTestata testataBolla;

   /**
    * Attributo AziendaId.
    */
   protected String idAzienda;

   /**
    * Attributo azione.
    */
   protected char azione = ReportDdtBollaTestata.STAMPA;

   /**
    * Attributo dataStampa.
    */
   protected java.sql.Date dataStampa = TimeUtils.getCurrentDate();

   /**
    * Attributo datainizioTrasporto.
    */
   protected java.sql.Date dataInizioTrasporto = TimeUtils.getCurrentDate(); //...LP 1418

   /**
    * Attributo oraInizioTrasporto.
    */
   protected java.sql.Time oraInizioTrasporto = TimeUtils.getCurrentTime(); //...LP 1418

   /**
    * Attributo stampaInLingua.
    */
   private boolean stampaInLingua = false;

   /**
    * Attributo descrModalitaSpedizione.
    */
   protected String descrModalitaSpedizione;

   /**
    * Attributo descrModalitaConsegna.
    */
   protected String descrModalitaConsegna;

   /**
    * Attributo descrAspettoEsteriore.
    */
   protected String descrAspettoEsteriore;

   /**
    * Attributo descrCausaleTrasporto.
    */
   protected String descrCausaleTrasporto;

   /**
    * Attributo descrVettore1.
    */
   protected String descrVettore1;

   /**
    * Attributo descrVettore2.
    */
   protected String descrVettore2;

   /**
    * Attributo descrVettore3.
    */
   protected String descrVettore3;

   /**
    * Attributo causaleTrasporto.
    */
   protected Proxy causaleTrasporto = new Proxy(CausaleTrasporto.class);

   /**
    * Attributo modalitaSpedizione.
    */
   private Proxy modalitaSpedizione = new Proxy(ModalitaSpedizione.class);

   /**
    * Attributo modalitaConsegna.
    */
   private Proxy modalitaConsegna = new Proxy(ModalitaConsegna.class);

   /**
    * Attributo vettore1.
    */
   private Proxy vettore1 = new Proxy(FornitoreAcquisto.class);

   /**
    * Attributo vettore2.
    */
   private Proxy vettore2 = new Proxy(FornitoreAcquisto.class);

   /**
    * Attributo vettore3.
    */
   private Proxy vettore3 = new Proxy(FornitoreAcquisto.class);

   /**
    * Attributo aspettoEsteriore.
    */
   private Proxy aspettoEsteriore = new Proxy(AspettoEsteriore.class);

   /**
    * Attributo neroColli.
    */
   private int numeroColli;

   /**
    * Attributo pesoLordo.
    */
   private BigDecimal pesoLordo = new BigDecimal("0");

   /**
    * Attributo pesoNetto.
    */
   private BigDecimal pesoNetto = new BigDecimal("0");

   /**
    * Stringa che corrisponde alla lingua di default.
    */
   /* Revision:
    * Fix #    Date          Owner      Description
    * 10972    12/ 6/2009    Ryo        Sostituito getFrameworkLocaleString() con getCompanyDefaultLocale()
    */
// protected static final String linguaDefault = SystemParam.getFrameworkLocaleString();  // Fix 10972 Ryo
   protected static final String linguaDefault = SystemParam.getCompanyDefaultLocale();   // Fix 10972 Ryo

   /**
    * Stringa che indica la lingua in cui stampare.
    */
   protected String lingua;

   /**
    * Contatore delle righe.
    */
   protected int iContatoreRighe = 0; //...LP 2059

   /**
    * Contatore delle testate.
    */
   protected int iContatoreTestate = 0; //...LP 2059

   /**
    * Progressivo della bolla.
    */
   protected String iProgressivo; //...LP 2059

   /**
    * Documento di vendita da stampare.
    */
   protected DocumentoVendita docVenTes;  //...LP 2059

   /**
    * Contatore per numerare i documenti in prestampa.
    */
   protected int numPrestampa = 0;

   /**
    * Attributo iNumeroDocumento.
    */
   protected String iNumeroDocumento;

   /**
    * Attributo iNumeroDocECommerce.
    */
   protected String iNumeroDocECommerce; //27284 
   
   /**
    * Per la gestone dei commenti.
    */
   //Fix 3737 - inizio
 	//Fix 23171 inizio
 	/*
   public static Task task = null;
   public static Entity entity = null;
 	*/
   public Task task = null;
   public Entity entity = null;	
 	//Fix 23171 fine
   //Fix 3737 - fine

   /**
    * ColonneFiltri.
    */
   public ColonneFiltri cfB;

   //...FIX 1634 inizio

   /**
    * iRagioneSocaleDest.
    */
   public String iRagioneSocaleDest = null;

   /**
    * iIndirizzoDestinatario.
    */
   public String iIndirizzoDestinatario = null;

   /**
    * iLocalitaDestinatario.
    */
   public String iLocalitaDestinatario = null;

   /**
    * iCAPDestinatario.
    */
   public String iCAPDestinatario = null;

   /**
    * iClienteDestinatario.
    */
   public Proxy iClienteDestinatario = new Proxy(ClienteVendita.class);

   /**
    * iIndirizzo.
    */
   public Proxy iIndirizzo = new Proxy(Indirizzo.class);

   /**
    * iNazione.
    */
   public Proxy iNazione = new Proxy(Nazione.class);

   /**
    * iProvincia.
    */
   public Proxy iProvincia = new Proxy(Provincia.class);

   /**
    * isStampaSingola.
    */
   public boolean isStampaSingola = false;

   //...FIX 1634 fine

   /**
    * Attributo iNumeratoreBolla.
    */
   protected NumeratoreHandler iNumeratoreBolla;

   /**Mod.3210
    * Attributo iBarcode.
    */
   protected String iBarcode;
   protected String iBarcodeGRD;//Fix 31084    

   protected boolean isCompletatoConWarning = false; // Fix 8919

   //Fix 11267
   protected SchedaDiTrasporto iSchedaDiTrasporto = null;
   protected String iTargaMezzo;
   //fine 11267

   protected BigDecimal iVolume = new BigDecimal("0"); //Fix 13110

   protected boolean iRicalcoloPesi = false; //Fix 14931

   protected int reportNr = 0;//Fix 14762

   //Fix 24719 inizio
   public static final String DDT_TES_ENTITY = "DdtTestata";
   public static final String DDT_TES_TASK = "NEW";
   
   protected it.thera.thip.base.comuniVenAcq.DdtTes ddtTestata = null;
   protected Integer cptDetRiga = new Integer(1);
   protected Integer cptIdRiga = new Integer(1);
   protected it.thera.thip.base.comuniVenAcq.DdtRigPrm rigaPrm;
   protected it.thera.thip.base.comuniVenAcq.DdtRigSec rigaSec;
   protected boolean isRigaLottoPrm = true;

   String iProgressivoBolla = null;
   String iNumeroBollaFormattato = null;
   boolean isPrimaDoc = true;
   boolean isUltimoDoc = false;
   //Fix 24719 fine
   public boolean daDDT = false;//Fix 26807
   /**
    * Costruttore.
    */
   public ReportDdtBollaBatch(){
   super();
   impostaIdAzienda();
   riempiCondizioniOrdinamento();
   riempiCondizioniFiltro();
   //Fix 11267
   iSchedaDiTrasporto = (SchedaDiTrasportoVE) Factory.createObject(SchedaDiTrasportoVE.class);
   //fine 11267
   }

   /**
    * Valorizza l'attributo.
    * Imposta il codice dell'azienda in base all'azienda corrente.
    */
   public void impostaIdAzienda() {
      setIdAzienda(Azienda.getAziendaCorrente());
   }

   /**
    * Valorizza l'attributo.
    * @param idAz String
    */
   public void setIdAzienda(String idAz) {
      idAzienda = idAz;
      setIdAziendaInternal(idAz); // Fix 23548
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getIdAzienda() {
      return idAzienda;
   }

// Fix 08723 Inizio
   public char getTipoDestinatario()
   {
      return iTipoDestinatario;
   }

   public void setTipoDestinatario(char tipoDestinatario)
   {
      iTipoDestinatario = tipoDestinatario;
   }

   public ErrorMessage checkRagioneSocaleDest()
   {
      if(getTipoDestinatario()==TipoDestinatario.MANUALE && (getRagioneSocaleDest()==null||getRagioneSocaleDest().equals(""))){
         return new ErrorMessage("BAS0000000");
      }
      return null;
   }
// Fix 08723 Fine

   /**
    * Metodo che indica quali colonne sono utilizzabili per l'ordinamento.
    */
   public void riempiCondizioniOrdinamento() {
      ColonneFiltri cfA = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","DataDocumento", false);
      cfB = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroDocumento", false);
      ColonneFiltri cfC = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Cliente", false);
      ColonneFiltri cfD = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Agente", false);
      //Fix 06562 inizio
      ColonneFiltri cfD1 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Subagente", false);
      //Fix 06562 fine
      ColonneFiltri cfE = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Zona", false);
      ColonneFiltri cfF = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Vettore1", false);
      ColonneFiltri cfG = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","GiroConsegne", false);
      ColonneFiltri cfH = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","ClienteCAP", false);
      // Fix 21947 inizio
      ColonneFiltri cfI = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","DataBolla", false);
      ColonneFiltri cfJ = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroBolla", false);
      // Fix 21947 fine
      Vector orderBy = new Vector();
      Vector selColrderBy = new Vector();
      selColrderBy.add(cfC);
      selColrderBy.add(cfA);
      selColrderBy.add(cfB);
      orderBy.add(cfA);
      orderBy.add(cfB);
      orderBy.add(cfC);
      orderBy.add(cfD);
      //Fix 06562 inizio
      orderBy.add(cfD1);
      //Fix 06562 fine
      orderBy.add(cfE);
      orderBy.add(cfF);
      orderBy.add(cfG);
      orderBy.add(cfH);
      // Fix 21947 inizio
      orderBy.add(cfI);
      orderBy.add(cfJ);
      // Fix 21947 fine
      condizioniOrderBy = new CondizioniOrdinamento(orderBy);
      //Fix 06562 inizio
      //condizioniOrderBy.setColonneSelezionate(selColrderBy);
      //Fix 06562 fine
   }

   /**
    * Metodo che indica quali colonne sono utilizzabili per i filtri.
    */
   public void riempiCondizioniFiltro() {
      ColonneFiltri cf1 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","DataDocumento", false);
      //ColonneFiltri cf2 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroDocumento","DocVenRicercaNrDocumento","NumeroDocumento", true);
      //Fix 5987 GMA Inizio
      //ColonneFiltri cf2 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroDocumento","DocVenRicercaNrDocumento","NumeroDocumento", true);
      ColonneFiltri cf2= ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroDocumento", "DocumentoVendita","NumeroDocumento", true);
      cf2.setAdditionalClassAdName("AnnoDocumento");
      cf2.setUsaDescrizioneClasseRelazionata(true);
      //Fix 5987 GMA Fine
      ColonneFiltri cf3 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Causale","CausaleDocumentoVendita","Descrizione.Descrizione", true);
      ColonneFiltri cf4 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","DataBolla", false);
      //ColonneFiltri cf5 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroBolla","DocVenRicercaNrBolla","NumeroDocumento", true);
      //Fix 5987 GMA Inizio
//    ColonneFiltri cf5 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroBolla","DocVenRicercaNrBolla","NumeroDocumento", true);
      ColonneFiltri cf5 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","NumeroBolla","DocumentoVenditaBolla ","NumeroBolla", true);
      cf5.setAdditionalClassAdName("AnnoBolla");
      //cf5.setUsaDescrizioneClasseRelazionata(true);
      //Fix 5987 GMA Fine
      ColonneFiltri cf6 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Cliente","ClienteVendita","RagioneSociale", true);
      ColonneFiltri cf7 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Agente","Agente","Descrizione.Descrizione", true);
      //Fix 06562 inizio
      ColonneFiltri cf71 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Subagente","Agente","Descrizione.Descrizione", true);
      //Fix 06562 fine
      ColonneFiltri cf8 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Zona","Zona","Descrizione.Descrizione", true);
      ColonneFiltri cf9 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","Vettore1","FornitoreAcquisto","RagioneSociale", true);
      ColonneFiltri cf10 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","GiroConsegne","GiroConsegne","Descrizione.Descrizione", true);
      ColonneFiltri cf11 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","ClienteCAP", true);
      ColonneFiltri cf12 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","IdUtenteCrz", true);
      ColonneFiltri cf13 = ColonneFiltri.creaColonnaFiltro("DocumentoVenditaPerReport","IdUtenteAgg", true);
      Vector where = new Vector();
      where.add(cf1);
      where.add(cf2);
      where.add(cf3);
      where.add(cf4);
      where.add(cf5);
      where.add(cf6);
      where.add(cf7);
      //Fix 06562 inizio
      where.add(cf71);
      //Fix 06562 fine
      where.add(cf8);
      where.add(cf9);
      where.add(cf10);
      where.add(cf11);
      where.add(cf12);
      where.add(cf13);
      //Fix 18448 - inizio
      riempiCondizioniFiltroPers(where);
      //Fix 18448 - fine
      condizioniWhere = new CondizioniFiltri(where);
   }

   /**
    * Metodo che deve essere implementato quando si eredita dalla classe BatchRunnable.
    * @return il nome del classAd della classe erede concreta.
    */
   protected String getClassAdCollectionName() {
      return "ReportDdtBollaBatch";
   }

// fix 06642 >
   // recupera key dei documenti
   protected List recuperaKeysDocumenti(String myWhere, String myOrderBy) {
	  
      List keysDoc = new ArrayList();
      String stmt = "SELECT ID_AZIENDA, ID_ANNO_DOC, ID_NUMERO_DOC FROM " + DocumentoVenditaTM.TABLE_NAME;
      if (myWhere != null && !myWhere.trim().equals("")) {
         stmt += " WHERE " + myWhere;
      }
      if (myOrderBy != null && !myOrderBy.trim().equals("")) {
         stmt += " ORDER BY " + myOrderBy;
      }

      //Fix 18448 - inizio
      stmt = getSQLPers(stmt);
      output.println(stmt);
      //Fix 18448 - fine

      CachedStatement cs = new CachedStatement(stmt);
      ResultSet rs = null;
      try {
         rs = cs.executeQuery();
         while (rs.next()) {
            String idAzienda = rs.getString(DocumentoVenditaTM.ID_AZIENDA);
            String idAnnoDoc = rs.getString(DocumentoVenditaTM.ID_ANNO_DOC);
            String idNumeroDoc = rs.getString(DocumentoVenditaTM.ID_NUMERO_DOC);
            String key = KeyHelper.buildObjectKey(new String[] {idAzienda, idAnnoDoc, idNumeroDoc});
            keysDoc.add(key);
         }
      }
      // Fix 8920 ini
      catch(BatchStoppedException ex){
         throw ex;
      }
      // Fix 8920 fin
      catch (Throwable t) {
         t.printStackTrace(Trace.excStream);
      }
      finally {
         try {
            if (rs != null) {
               rs.close();
            }
            cs.free();
         }
         // Fix 8920 ini
         catch (SQLException t) {
            //catch (Throwable t) {
            // Fix 8920 fin
            t.printStackTrace(Trace.excStream);
         }
      }
      return keysDoc;
   }
// fix 06642 <

   /**
    * @return boolean
    */
   public boolean createReport() {
 //    Modifica EXP_OB ini
     //String s = "";//Fix 14762
 //    Modifica EXP_OB fin

     boolean ret = true; //Fix 7987 PM

     // Fix 8920 ini
     //boolean contatoreAvanzato = false;Fix 14762
     //boolean numeratoreAssegnato = false;Fix 14762
     // Fix 8920 fin
     try {

       setIdAziendaInternal(getIdAzienda());
       //Fix 23545 inizio
       boolean valido = controlloValiditaDocPers();
       if(!valido)
    	   return false ;
       //Fix 23545 fine
       //...Se la stampa è lanciata da un documento imposto i parametri.
       if (getNumeroDocumento() != null && !getNumeroDocumento().equals("") && !getNumeroDocumento().equals("null")) {
         riempiParametriDocumento();
         isStampaSingola = true;
       }

       gestionePesoLordo(isStampaSingola); //Fix 14931 il peso lordo con ceramiche può essere calcolato

       //...inizializazioni necessarie per gestione commenti
       //Fix 3737 - inizio
       /*
              entity = Entity.elementWithKey("ReportDdtBolla",Entity.NO_LOCK);
              if (entity != null) {
                Iterator i = entity.getTasks().iterator();
                while(i.hasNext()) {
        task = (Task)i.next();
        if (task.getId().equals(getTaskId()))
          break;
                }
              }
        */
       if (entity == null) {
         entity = Entity.elementWithKey("ReportDdtBolla", Entity.NO_LOCK);
         String taskKey = KeyHelper.buildObjectKey(new String[] {"ReportDdtBolla", getTaskId()});
         task = Task.elementWithKey(taskKey, Entity.NO_LOCK);
       }
     }
     catch (Exception ex) {
       ex.printStackTrace();
     }
     //Fix 3737 - fine

 //       IT FIX 3210 - inizio
     if (getAzione() == ReportDdtBollaTestata.PRESTAMPA) {
       setDocDgtEnabled(false);
       setSSDEnabled(false);
     }
 //       IT FIX 3210 - fine

     String myWhere = costruisciWhere();
     //String myOrderBy = condizioniOrderBy.getCondizioneOrderBy();//Fix 14762
     
      myWhere = myWhere+ " AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STATO +" ='V' ";// Fix 40892

     //Fix 14762 inizio
     Iterator elencoLingueIter = getElencoLingue(myWhere).iterator();
     while (elencoLingueIter.hasNext()) {
       lingua = (String) elencoLingueIter.next();
       String w = myWhere;
       if (getStampaInLingua()) {
         if (lingua.equals(linguaDefault))
           w = w + " AND (R_LINGUA = '" + linguaDefault + "' OR R_LINGUA IS NULL)";
         else
           w = w + " AND R_LINGUA = '" + lingua + "'";
       }
       try {
         iContatoreTestate = 0;
         iContatoreRighe = 0;

         int rcAvRep = 0;
         rcAvRep = creaAvailableReport();
         if (rcAvRep > 0)
           ConnectionManager.commit();
         
         //Fix 31084 Inizio
         rcAvRep = creaAvailableReportGRD();
         if (rcAvRep > 0)
           ConnectionManager.commit();
         //Fix 31084 Fine
         
       }
       catch (Exception e) {
         e.printStackTrace(Trace.excStream);
       }
       //Fix 21492 inizio
       //ret = createReportInternal(w);
       boolean result = createReportInternal(w);
       //if (!ret) {
       if (!result) {
      	 //outputMsgDiDocumentiConErrori(); // Fix 19639
         //return false;
         ret = false;
         //Fix 21492 fine
       }
     }
     outputMsgDiDocumentiConErrori(); // Fix 19639
     //return true;//Fix 21492
     return ret;//Fix 21492
   }

    public boolean createReportInternal(String w) {
      String s = "";
      boolean ret = true;
      boolean contatoreAvanzato = false;
      boolean numeratoreAssegnato = false;
      try {
        String myOrderBy = condizioniOrderBy.getCondizioneOrderBy();

        //Fix 18448 - inizio (dato che la stringa SQL potrebbe cambiare la facciamo stampare in recuperaKeysDocumenti dopo che è eventualmente già stata cambiata)
        //output.println("SELECT * FROM "+ SystemParam.getSchema("THIP") +"DOC_VEN_TES WHERE " + w + " ORDER BY " + myOrderBy);
        //Fix 18448 - fine

        //Fix 24719 inizio
        List docsRaggruppaList = null;
        List keysDoc = null;
        PersDatiVen ptVen = PersDatiVen.getCurrentPersDatiVen();
        
        
        if(ptVen.isAccorpamentoDDT() && !isStampaSingola){
           myOrderBy = generaCondizioneOrderBy(ptVen,myOrderBy);
           docsRaggruppaList = raggruppaDocumenti(w, myOrderBy);
        }
        else
        //Fix 24719 fine
          //List keysDoc = this.recuperaKeysDocumenti(w, myOrderBy);//Fix 24719
          keysDoc = this.recuperaKeysDocumenti(w, myOrderBy);//Fix 24719

        //Fix 24719 inizio
        if(getAzione() == ReportDdtBollaTestata.RISTAMPA || getAzione() == ReportDdtBollaTestata.RIS_COL){
          if(ptVen.isAccorpamentoDDT() && !isStampaSingola)
            docsRaggruppaList = gestioneDocsRaggDDT(ptVen,docsRaggruppaList, keysDoc);
          else{
            keysDoc = gestioneDocsRaggDDT(ptVen, docsRaggruppaList, keysDoc);
          }
        }

        Iterator iterDocsRag = null;
        if(docsRaggruppaList != null)
           iterDocsRag = docsRaggruppaList.iterator();

        boolean isLinguaSetted = false;//Fix 24719
        
        while((iterDocsRag != null && iterDocsRag.hasNext()) || keysDoc != null){
          if(iterDocsRag != null && ptVen.isAccorpamentoDDT() && !isStampaSingola)
            keysDoc = (List)iterDocsRag.next();
          
          iProgressivoBolla = null;
          iNumeroBollaFormattato = null;
          isPrimaDoc = true;
          isUltimoDoc = false;

          boolean assegnatoProgressivo = false;
          int numeroDocsPerFattura = keysDoc.size(); // Fix 29775 

          boolean okConvalidaDocsDDT = true;//Fix 30719
        //Fix 24719 fine
        for (int i = 0; i < keysDoc.size(); i++) {

          //Fix 24719 inizio

          //if(i !=0)//Fix 27098
            //isPrimaDoc = false;//Fix 27098
          if(i ==(keysDoc.size()-1))
            isUltimoDoc = true;
          //Fix 24719 fine
          contatoreAvanzato = false;
          numeratoreAssegnato = false;

          //if(!ptVen.isAccorpamentoDDT() || i==0)//Fix 24719 //Fix 27098
          if(!ptVen.isAccorpamentoDDT() || isPrimaDoc)//Fix 27098        	  
            iContatoreRighe = 0;

          String keyDoc = (String) keysDoc.get(i);
          
          //Fix 24719 inizio
          /*output.println("\n++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
          output.println("\nDOCUMENTO PROCESSATO DI CHIAVE " + keyDoc);
          output.println("\nDATA E ORA: " + TimeUtils.getCurrentTimestamp().toString());*/
          //Fix 24719 fine

          docVenTes = (DocumentoVendita) Factory.createObject(DocumentoVendita.class);

          docVenTes.setKey(keyDoc);
          boolean isOk = docVenTes.retrieve();
          docVenTes.setAggiornaDDT(false);//Fix 42706
          //DocumentoTestata.raggruppaRigheStessoOrdine(docVenTes); //Fix 18361 PM //Fix 18579 PM
	      if (isDocumentoAccettato()) {		//Fix 28846
	          DocumentoTestata.raggruppaRigheStessoOrdine(docVenTes);//Fix 18562
	          DocumentoTestata.raggruppaRigheStessaRigaOrdine(docVenTes); // Fix 19204
	          //Fix 15251 PM >
	          /*if (getAzione() == ReportDdtBollaTestata.STAMPA && (docVenTes.getCliente().getBloccoEvasione() != null
	            && docVenTes.getCliente().getBloccoEvasione().getTipoBlocco() == DocEvaVen.BL_AMMINISTRATIVO)) {
	            output.println(ResourceLoader.getString(FILE_PROPERTIES, "NoDocs") + " --- " + docVenTes.getKey());
	            output.println("\n");
	            continue;
	          }*/
	
	          if (getAzione() == ReportDdtBollaTestata.STAMPA)
	          {
	          	PersDatiGen pdg = PersDatiGen.getCurrentPersDatiGen();
	      	  	if ((pdg != null && pdg.isFidoSuClienteFatturazione() && docVenTes.getClienteFatturazione() != null && docVenTes.getClienteFatturazione().getBloccoEvasione() != null
	                    && docVenTes.getClienteFatturazione().getBloccoEvasione().getTipoBlocco() == DocEvaVen.BL_AMMINISTRATIVO)
	                   ||
	                   (docVenTes.getCliente().getBloccoEvasione() != null && docVenTes.getCliente().getBloccoEvasione().getTipoBlocco() == DocEvaVen.BL_AMMINISTRATIVO))
	      	  	{
				output.println(ResourceLoader.getString(FILE_PROPERTIES, "NoDocs") + " --- " + docVenTes.getKey());
	                        output.println("\n");
	                        continue;
	          	}
	
	          }
	
	          //Fix 15251 PM <
	
	          //...Se il documento non ha righe non salvo l'availableReport.
	          boolean haveRigaKitNGMSenzaComponenti = false;//Fix 27098
	          List docVenRigIt = new ArrayList();
	          if (isOk) {
	            docVenRigIt = docVenTes.getRigheOrdinate();
	            //Fix 27098 inizio
	            haveRigaKitNGMSenzaComponenti = haveRigaKitNGMSenzaComponenti(docVenTes);
	            if(haveRigaKitNGMSenzaComponenti)
	            	ret = false;
	            //Fix 27098 fine
	          }
	          //if (isOk && !docVenRigIt.isEmpty()) {//Fix 27098
	          if (isOk && !docVenRigIt.isEmpty() && !haveRigaKitNGMSenzaComponenti) {//Fix 27098
	
	            contatoreAvanzato = true;
	
	            //Fix 24719 inizio
	            if(ptVen.isAccorpamentoDDT() && !isStampaSingola){
	              //if(i == 0){//27098
	              if(isPrimaDoc){//27098
	                cptIdRiga = new Integer(1);
	                iContatoreTestate++;
	                testataBolla = (ReportDdtBollaTestata) Factory.createObject(ReportDdtBollaTestata.class.getName());
	              }
	              testataBolla.getDocsAccList().add(docVenTes);
	            }
	            else{
	              cptIdRiga = new Integer(1);
	              isUltimoDoc = true;
	              isPrimaDoc = true;
	              iContatoreTestate++;//Fix 24719 fine
	              testataBolla = (ReportDdtBollaTestata) Factory.createObject(ReportDdtBollaTestata.class.getName());
	              //boolean assegnatoProgressivo = false; // Fix 24719
	              assegnatoProgressivo = false; // Fix 24719
	            }
	
	
	
	            String numBollaProgr = null;
	            String numBollaFormattato = null;
	            java.sql.Date dataBolla = null;
	            String annoBolla = null;
	
	            //if (i == 0) { Fix 24719
	            if (!isLinguaSetted ) {//Fix 24719
	              isLinguaSetted = true;//Fix 24719
	              setPropertiesLblLanguage(lingua);
	              updateJobParameters();
	            }
	
	            //...Devo aggiornare DOC_VEN_TES solo se l'azione è STAMPA
	            if (getAzione() == ReportDdtBollaTestata.STAMPA) {
	              docVenTes.setBollaStampata(StatoAttivita.ESEGUITO);
				  docVenTes.setStatoGRD(isStampaGrdAttivo()?DdtTes.STATO_GRD_IN_ATTESA:DdtTes.STATO_GRD_NO);//Fix 31387
	              if ((docVenTes.getNumeroBolla() == null || docVenTes.getNumeroBolla().equals(""))) {
	                if (getDataStampa() != null)
	                  docVenTes.setDataBolla(getDataStampa());
	                else
	                  docVenTes.setDataBolla(TimeUtils.getCurrentDate());
	              }
	              //Fix 25972 inizio
	              docVenTes.setDataInizioTrasporto(getDataInizioTrasporto());
	              docVenTes.setOraInizioTrasporto(getOraInizioTrasporto());
	              //Fix 25972 fine
	
	              //...Se DataBolla cade nel periodo di esenzione fissato sul Cliente-Contabile si deve
	              //...forzare su DOC_VEN_TES l'assoggettamentoIva con il valore dell'assoggettamento di
	              //...esenzione codificato su Cliente-Vendita
	              if (!PersDatiVen.getCurrentPersDatiVen().isDichiarIntentoSuImporto()) //Fix 25053 PM
	              {
	            	  ClienteVendita clienteDichIntento = getClienteFatturazione(docVenTes);
	            	  if (clienteDichIntento.getCliente().getValDichIntento().checkValidity(docVenTes.getDataBolla())) {
	            		  AssoggettamentoIVA assogg = clienteDichIntento.getAssoggettamentoIVA();
	            	  if (assogg != null)
	            		  docVenTes.setAssoggettamentoIVA(assogg);
	                  }
	              } //Fix 25053 PM
	
	              //...Imposto il numero della bolla in base al numeratore indicato nella testata
	              //Fix 24719 inizio
	              //if(!ptVen.isAccorpamentoDDT() || i==0)//Fix 27098
	              if(!ptVen.isAccorpamentoDDT() || isPrimaDoc)//Fix 27098
	              { // Fix 24719 fine
	              iNumeratoreBolla = (NumeratoreHandler) Factory.createObject(NumeratoreHandler.class); ;
	              iNumeratoreBolla.setOwner(docVenTes);
	              iNumeratoreBolla.setNumeratore(docVenTes.getNumeratoreBolla());
	              iNumeratoreBolla.setIdAzienda(docVenTes.getIdAzienda());
	              iNumeratoreBolla.setIdNumeratore(docVenTes.getIdNumBolle());
	              iNumeratoreBolla.setIdSerie(docVenTes.getIdSerieNumBolle());
	              if(docVenTes.getIdSottoSerieBolla() != null && !docVenTes.getIdSottoSerieBolla().trim().equals(""))//Fix 20089
	                iNumeratoreBolla.setIdSottoserie(docVenTes.getIdSottoSerieBolla());//Fix 20089
	              }//Fix 24719
	
	              if (docVenTes.getNumeroBolla() != null && !docVenTes.getNumeroBolla().equals("")) {
	                iNumeratoreBolla.setDataDocumento(docVenTes.getDataBolla());
	                docVenTes.setAnnoBolla(iNumeratoreBolla.getAnno());
	                String numeroBollaFmt = iNumeratoreBolla.buildIdProgressivoFormattato(
	                  docVenTes.getAnnoBolla(), docVenTes.getIdSerieNumBolle(),
	                  docVenTes.getIdSottoSerieBolla(), docVenTes.getNumeroBolla().substring(4));
	                docVenTes.setNumeroBollaFormattato(numeroBollaFmt);
	
	                //Fix 24719 inizio
	                iProgressivoBolla = docVenTes.getNumeroBolla();
	                iNumeroBollaFormattato = docVenTes.getNumeroBollaFormattato();
	                //Fix 24719 Fine
	
	                if (!ReportDdtBollaBatch.controllaProgressivo(docVenTes)) {
	                  output.println("\n*** ERRORE IN STAMPA DOCUMENTO " + docVenTes.getNumeroDocumentoFormattato() + " ***");
	                  output.println("*** PROGRESSIVO BOLLA " + docVenTes.getNumeroBolla() + " GIA IN USO ***");
	                  output.println("*** BOLLA NON STAMPATA");
	                  iContatoreTestate--;
	                  ret = false;
	                  //Fix 24719 inizio
	                  if(ptVen.isAccorpamentoDDT() && !isStampaSingola)
	                    break;
	                  else //Fix 24719 Fine
	                    continue;
	                }
	              }
	              else {
	                //if(!ptVen.isAccorpamentoDDT() || i==0)// Fix 24719//Fix 27098
	            	if(!ptVen.isAccorpamentoDDT() || isPrimaDoc)// Fix 24719//Fix 27098 
	                {// Fix 24719
	                iNumeratoreBolla.setDataDocumento(getDataStampa());
	                docVenTes.setAnnoBolla(iNumeratoreBolla.getAnno());
	                docVenTes.setNumeroBolla(iNumeratoreBolla.getIdProgressivo());
	                docVenTes.setNumeroBollaFormattato(iNumeratoreBolla.getIdProgressivoFormattato());
	                iProgressivoBolla = docVenTes.getNumeroBolla();//Fix 24719
	                iNumeroBollaFormattato = docVenTes.getNumeroBollaFormattato();//Fix 24719
	                numeratoreAssegnato = true;
	                if (!ReportDdtBollaBatch.controllaProgressivo(docVenTes)) {
	                  output.println("\n*** ERRORE IN STAMPA DOCUMENTO " + docVenTes.getNumeroDocumentoFormattato() + " ***");
	                  output.println("*** PROGRESSIVO BOLLA " + docVenTes.getNumeroBolla() + " GIA IN USO ***");
	                  // provo con un nuovo progressivo : è necessario resettare anno
	                  // e numero su NumeratoreHandler e poi riinizializzare tutto per innescare il meccanismo
	                  // di assegnamento di un nuovo progressivo
	                  iNumeratoreBolla.setAnno(null);
	                  iNumeratoreBolla.setIdProgressivo(null);
	                  iNumeratoreBolla.setIdProgressivoFormattato(null);
	                  iNumeratoreBolla.setNumero(null);
	                  docVenTes.setNumeroBolla(iNumeratoreBolla.getIdProgressivo());
	                  docVenTes.setNumeroBollaFormattato(iNumeratoreBolla.getIdProgressivoFormattato());
	                  //Fix 24719 Inizio
	                  iProgressivoBolla = docVenTes.getNumeroBolla();
	                  iNumeroBollaFormattato = docVenTes.getNumeroBollaFormattato();
	                  //Fix 24719 Fine
	                  if (!ReportDdtBollaBatch.controllaProgressivo(docVenTes)) {
	                    output.println("\n*** ERRORE IN STAMPA DOCUMENTO " + docVenTes.getNumeroDocumentoFormattato() + " ***");
	                    output.println("*** PROGRESSIVO BOLLA " + docVenTes.getNumeroBolla() + " GIA IN USO ***");
	                    output.println("*** BOLLA NON STAMPATA");
	                    iContatoreTestate--;
	                    ret = false;
	                    //Fix 24719 inizio
	                    if(ptVen.isAccorpamentoDDT() && !isStampaSingola)
	                      break;
	                    else //Fix 24719 Fine
	                      continue;
	                  }
	                }
	                assegnatoProgressivo = true;
	              }//Fix 24719
	              //Fix 24719 Inizio
	              else
	              {
	                iNumeratoreBolla.setDataDocumento(getDataStampa());
	                docVenTes.setAnnoBolla(iNumeratoreBolla.getAnno());
	                docVenTes.setNumeroBolla(iProgressivoBolla);
	                docVenTes.setNumeroBollaFormattato(iNumeroBollaFormattato);
	              }//Fix 24719 Fine
	              }
	              //Fix 18448 - inizio
	              modificaDatiDocAzioneStampaPers(docVenTes);
	              //Fix 18448 - fine
	            }
	
	            //...Se l'azione è ristampa, allora aggiorno solo la data della bolla
	            else if (getAzione() == ReportDdtBollaTestata.RISTAMPA) {
	              docVenTes.setBollaStampata(StatoAttivita.ESEGUITO);//27630	
	              docVenTes.setStatoGRD(isStampaGrdAttivo()?DdtTes.STATO_GRD_IN_ATTESA:DdtTes.STATO_GRD_NO);//Fix 31387
	              docVenTes.setDataBolla(getDataStampa());
	              //Fix 25972 inizio
	              docVenTes.setDataInizioTrasporto(getDataInizioTrasporto());
	              docVenTes.setOraInizioTrasporto(getOraInizioTrasporto());
	              //Fix 25972 fine
	            }
	            numBollaProgr = docVenTes.getNumeroBolla();
	            numBollaFormattato = docVenTes.getNumeroBollaFormattato();
	            annoBolla = docVenTes.getAnnoBolla();
	            dataBolla = docVenTes.getDataBolla();
	
	            //...Se il documento è stampato singolarmente riporto sulla testata
	            //...quello che viene indicato nel tabbed spedizioni
	            //if (isStampaSingola) { //27284
	            //72XXX	DSSOF3 Remmare isStampaSingola in quanto voglio riportare i dati di spedizione su tutti i doc
	            if (/*isStampaSingola && */this.getNumeroDocECommerce() == null) { //27284            
	              riportaSpedSuDoc();
	            }
	            else//36008
	            	docVenTes.setSttRicPVPrimaStpBolla(docVenTes.isRicalcolaPesiEVolume());//36008
	
	            iBarcodeGRD = null;//Fix 31084
	            //if (isDocDgtEnabled()) {//Fix 24719
	           // if (isDocDgtEnabled() && isStampaSingola) {//Fix 24719
	            if (isDocDgtEnabled()) {//Fix 33089
	              //Fix 20592/20672 inizio
	              //String chiaveEntita = KeyHelper.buildObjectKey(new String[] {docVenTes.getIdAzienda().trim(), docVenTes.getAnnoDocumento().trim(), docVenTes.getNumeroDocumento().trim()});
                String chiaveEntita = KeyHelper.buildObjectKey(new String[] {docVenTes.getIdAzienda().trim(), docVenTes.getAnnoDocumento().trim(), docVenTes.getNumeroDocumento()});//Fix 29917
                   //21053 DZ
	              //setIdEntita(Entity.findEntityId(DocumentoVendita.class));
	              //setChiaveEntita(chiaveEntita);
	              //String chiaveDocumento = KeyHelper.buildObjectKey(new String[] {docVenTes.getIdAzienda().trim(), annoBolla.trim(), numBollaProgr.trim()});//21053 DZ
                String chiaveDocumento = KeyHelper.buildObjectKey(new String[] {docVenTes.getIdAzienda().trim(), annoBolla.trim(), numBollaProgr});//Fix 29917 
                gestioneEntitaAssociate(DocumentoVendita.class, chiaveDocumento,chiaveEntita);
	              //21053 DZ
	              //Fix 20592/20672 fine
	              String key = KeyHelper.buildObjectKey(new String[] {getIdAzienda(), getReportId()});
	              DescrittoreStampaDgt descrStpDgt = DescrittoreStampaDgt.elementWithKey(key, PersistentObject.NO_LOCK);
	              if (descrStpDgt != null && descrStpDgt.getTipoDocumentoDigitale().isScannerizzazione()) {
	                CreaDocumentoDigitale cDocDgt = (CreaDocumentoDigitale) Factory.createObject("it.thera.thip.base.documentoDgt.CreaDocumentoDigitale");
	                cDocDgt.initialize(descrStpDgt);
	                cDocDgt.setAnnoDoc(docVenTes.getAnnoBolla());
	                cDocDgt.setNumeroDoc(docVenTes.getNumeroBolla());
	                cDocDgt.setDataDoc(docVenTes.getDataBolla());
	                cDocDgt.setIdCliente(docVenTes.getIdCliente());
	                cDocDgt.setIdAgente(docVenTes.getIdAgente());
	                cDocDgt.setIdComessa(docVenTes.getIdCommessa());
			        /*Fix 20592/20672 //Fix 15475 inizio
	                try {
	                  String idEntita = Entity.findEntityId(docVenTes);
	                  String chiaveEntita = KeyHelper.buildObjectKey(new String[] {docVenTes.getIdAzienda().trim(), docVenTes.getAnnoDocumento().trim(), docVenTes.getNumeroDocumento().trim()});
	
	                  cDocDgt.setIdEntita(idEntita);
	                  cDocDgt.setChiaveEntita(chiaveEntita);
	                }
	                catch (SQLException ex) {
	                  ex.printStackTrace(Trace.excStream);
	                }//fine15475*///Fix 20592/20672
	                DocumentoDigitale docDgtExist = cDocDgt.verificaEsistenzaDocDgt();//Fix 38479
	                DocumentoDigitale d = cDocDgt.creaDocumentoDigitale();
	                if (d != null) {
	                //Fix 30984 ini
//                  String codDocDgt = "000000000" + d.getIdDocumentoDgt().toString();
//                  codDocDgt = codDocDgt.substring(codDocDgt.length() - 9, codDocDgt.length());
//                  String versioneDocDgt = "00" + d.getIdVersione().toString();
//                  versioneDocDgt = versioneDocDgt.substring(versioneDocDgt.length() - 2, versioneDocDgt.length());
//                  iBarcode = "P" + codDocDgt + versioneDocDgt;
                	iBarcode = d.calcolaBarcodePerStampa(availableReport.getReportModel());
                	//Fix 30984 fine
                	//Fix 31084 Inizio
                    boolean isGRDAttivo = isStampaGrdAttivo(); 
                    if (isGRDAttivo)
                    {
                    	PersDatiVen pdVen = PersDatiVen.getCurrentPersDatiVen();
                    	iBarcodeGRD =  d.calcolaBarcodePerStampaDipendente(pdVen.getReportGRD());
                    }else iBarcodeGRD = null;
                	//Fix 31084 Fine
                  //Fix 30984 fine
					// Fix 38479 inizio
					if (cDocDgt.isNewDocDgt() && !isDocDgtModificato(d, docDgtExist)) {
						ielencoCodiciDocDgtCreati.add(d.getIdDocumentoDgt());
					} else if (isDocDgtModificato(d, docDgtExist) && !verificaEsistenzaCodiciDocDgt(d)) {
						recuperaElencoDocDgtModificati(d);
					}
					// Fix 38479 fine
	                }
	              }
	            }
	            //Fix 24719 inizio
	            else
	              setIdEntita(Entity.findEntityId(DocumentoVendita.class));
	            //Fix 24719 fine
	
	            riempiReportDdtBollaTestata(docVenTes, iContatoreTestate, iBarcode);
	            String numOrdCorr = "";
	            String annoOrdCorr = "";
	            ordVenTes = null;
	
	            int j = 0;
	            DocumentoVenditaRiga docVenRiga= null;//Fix 24719
	            for (int k = 0; k < docVenRigIt.size(); k++) {
	              //DocumentoVenditaRiga docVenRiga = (DocumentoVenditaRiga) docVenRigIt.get(k);//Fix 24719
	            	docVenRiga = (DocumentoVenditaRiga) docVenRigIt.get(k);//Fix 24719	
	              //Fix 24719 inizio
	              if(k == 0){
            	 //if (docVenTes.getRaggruppamentoDDT() ) //Fix 29239 // Fix 29775 
                 if (docVenTes.getRaggruppamentoDDT() && numeroDocsPerFattura>1) //Fix 29239 // Fix 29775
	                 	riempiReportDdtBollaRigaDoc(docVenRiga,iContatoreTestate);
	                 riempiInfoTestataDocumento(docVenRiga,testataBolla.getDocsCommentiList(),iContatoreTestate); 
	              }    
	              //Fix 24719 fine
	
	              // inserisco la riga riferimento ordine se la riga corrente deriva da un ordine o
	              // se non deriva da un ordine e non è la prima riga della bolla (in questo caso
	              // la riga rif.ordine porta la dicitura "Riga integrazione ordine"
	              String annoOrdRiga = docVenRiga.getRAnnoOrd();
	              String numOrdRiga = docVenRiga.getRNumeroOrd();
	              //if ((numOrdRiga == null && !numOrdCorr.equals("")) ||//Fix 44475
	              if (((numOrdRiga == null && !numOrdCorr.equals("")) ||//Fix 44475
	                  (numOrdRiga != null && annoOrdRiga != null &&
	                   //(!annoOrdRiga.equals(annoOrdCorr) || !numOrdRiga.equals(numOrdCorr)))) {//Fix 44475
	   	                 (!annoOrdRiga.equals(annoOrdCorr) || !numOrdRiga.equals(numOrdCorr)))) && !isRigaMerceAValore(docVenRiga)) {//Fix 44475
	                //cambio ordine ...
	                ordVenTes = getOrdineRiga(docVenRiga);
	                riempiReportDdtBollaRigaRifOrdine(docVenRiga, iContatoreTestate);
	                annoOrdCorr = (annoOrdRiga != null) ? annoOrdRiga : "";
	                numOrdCorr = (numOrdRiga != null) ? numOrdRiga : "";
	                j++;
	              }
	              //...Devo aggiornare DOC_VEN_RIG solo se l'azione è STAMPA
	              if (getAzione() == ReportDdtBollaTestata.STAMPA) {
	                docVenRiga.setDataBolla(docVenTes.getDataBolla());
	                docVenRiga.setNumeroBolla(docVenTes.getNumeroBolla());
	              }
	
	              riempiReportDdtBollaRigaPrimaria(docVenRiga, docVenTes, iContatoreTestate);
	              j++;
	            }
	
	      	    riempiInfoPiedeDocumento(docVenRiga,testataBolla.getDocsCommentiPiedeList(),iContatoreTestate);//Fix 24719
	
	            //...chiamo metodo che aggiorna il magazzino eseguendo la convalida
	            if (getAzione() == ReportDdtBollaTestata.STAMPA || getAzione() == ReportDdtBollaTestata.RISTAMPA) {
	              // Fix 14723 --inizio
	  			  List warningCfgTemp = new ArrayList();
	  			  if(GestoreSaldi.isUtenteAutorizzatoForzaturaConfigTemporaneo()){
	  				warningCfgTemp = ServletGestioneDocumento.checkConfigurazioneTemporeano(docVenTes);
	  			  }
	              docVenTes.setUserData(testataBolla.getBatchJobId()+"");//Fix 24719
	  			  // Fix 14723 --fine
	              List errori = aggiornaRegistazioniMagazzino(docVenTes);
	              // Fix 14723 --inizio
				  boolean okCfgTemp = true;
				  Iterator warningIter = warningCfgTemp.iterator();
				  while (warningIter.hasNext()){
					if(okCfgTemp) {
					   output.println("\n*** WARNING NELLA CONVALIDA DEL DOCUMENTO "+ docVenTes.getNumeroDocumento() + " ***");
					   output.println("    <Registrazioni di magazzino aggiornate con "+ warningCfgTemp.size()+ " warning>");
					   okCfgTemp = false;
					 }
					 ErrorMessage err = (ErrorMessage)warningIter.next();
					 output.println("      <Warning: " + err.getText()+">");
					 if(errori.isEmpty()){
					   getBatchJob().setApplStatus(BatchJob.WITH_WARNING);
					 }
				   }
				   // Fix 14723 --fine
	              Iterator iter = errori.iterator();
	              boolean okConvalida = true;
	              boolean presenteErrore = GestoreDocumenti.getInstance().isPresenteErrore(errori);
	              if (!presenteErrore && !errori.isEmpty()) {
	                this.isCompletatoConWarning = true;
	              } while (iter.hasNext()) {
	                if (okConvalida && presenteErrore) {
	                  output.println("\n*** ERRORE NELLA CONVALIDA DEL DOCUMENTO " + docVenTes.getNumeroDocumento() + " ***");
	                  output.println("    <Registrazioni di magazzino aggiornate con " + errori.size() + " errori>");
	                  okConvalida = false;
                  	  okConvalidaDocsDDT = false;//Fix 30719
	                }
	                ErrorMessage err = (ErrorMessage) iter.next();
	                output.println("      <Errore: " + err.getLongText() + ">");
	              }
	
	              //...Se nella convalida ci sono stati errori eseghuo la regressione e cancello
	              //...la riga appena creata nella tabella RPT_DDTBOL_TES (in cascade con le righe)
	              if (errori.size() > 0 && presenteErrore) {
	                output.println("      <ERRORE IN CONVALIDA DEL DOCUMENTO>\n");
	                boolean ripristino = false;//Fix 24719
	                if (assegnatoProgressivo) {
	                  //boolean ripristino = ripristinaProgressivo(iNumeratoreBolla);//Fix 24719
	                  ripristino = ripristinaProgressivo(iNumeratoreBolla);//Fix 24719
	                  numeratoreAssegnato = false;
	                  if (ripristino) {
	                    output.println(
	                      "      <Numeratore del documento ripristinato correttamente. Numero " + numBollaProgr + ">\n");
	                  }
	                  else
	                    output.println("      <ERRORE NEL RIPRISTINO DEL NUMERATORE DEL DOCUMENTO (Numero perso = " + numBollaProgr + ">\n");
	                  if (ripristino) {
	                    docVenTes.setNumeroBolla(null);
	                    docVenTes.setNumeroBollaFormattato(null);
	                    docVenTes.setAnnoBolla(null);
	                    docVenTes.setDataBolla(null);
	                    numBollaProgr = docVenTes.getNumeroBolla();
	                    numBollaFormattato = docVenTes.getNumeroBollaFormattato();
	                    annoBolla = docVenTes.getAnnoBolla();
	                    dataBolla = docVenTes.getDataBolla();
	                  }
	                }
	                //Fix24719 inizio
	                List docsARegredire = getDocsARegredireList(docVenTes);
	                Iterator iterDocs = docsARegredire.iterator();
	                while(iterDocs.hasNext()){
	                   docVenTes = (DocumentoVendita)iterDocs.next();
	                    if (ripristino && docVenTes.getNumeroBolla() != null) {
	                      docVenTes.setNumeroBolla(null);
	                      docVenTes.setNumeroBollaFormattato(null);
	                      docVenTes.setAnnoBolla(null);
	                      docVenTes.setDataBolla(null);
	                    }
	                //Fix 24719 fine
	                docVenTes.setBollaStampata(StatoAttivita.NO); //serve per eseguire la regressione
	                docVenTes.setStatoGRD(DdtTes.STATO_GRD_NO);//Fix 31387
	                List errRegr = GestoreDocumenti.getInstance().regressione(docVenTes);
					docVenTes.setForzaDisattivaGestioneIntercompany(true);//Fix 24614
	                // segnalo eventuali errori in regressione
	                if (errRegr != null && errRegr.size() > 0) {
	                  output.println("      <ERRORE IN REGRESSIONE DEL DOCUMENTO>\n");
	                  Iterator iterErrRegr = errRegr.iterator();
	                  while (iterErrRegr.hasNext()) {
	                    ErrorMessage err = (ErrorMessage) iterErrRegr.next();
	                    output.println("      <Errore: " + err.getLongText() + ">");
	                  }
	                  // riassegno al documento i dati identificativi della bolla
	                  docVenTes.setNumeroBolla(numBollaProgr);
	                  docVenTes.setNumeroBollaFormattato(numBollaFormattato);
	                  docVenTes.setAnnoBolla(annoBolla);
	                  docVenTes.setDataBolla(dataBolla);
	                  // per rendere nuovamente possibile la stampa del documento da GUI
	                  docVenTes.setBollaStampata(StatoAttivita.NO);
	                  try {
	                    //Fix 18448 - inizio
	                    beforeSaveErroriPers(docVenTes);
	                    //Fix 18448 - fine
	                    docVenTes.setRicalcolaTrasporti(true);//Fix16001 RA
	                    int rc = docVenTes.save();
	                    if (rc < 0) {
	                      output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " errore = " + rc);
	                    }
	                  }
	                  catch (SQLException e) {
	                    output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " verificatasi eccezione");
	                    e.printStackTrace();
	                  }
	                }
	                if (docVenTes.getNumeroBolla() == null) {
	                  // la regressione ha resettato i dati identificativi della bolla: li riassegno
	                  // e salvo il documento
	                  docVenTes.setNumeroBolla(numBollaProgr);
	                  docVenTes.setNumeroBollaFormattato(numBollaFormattato);
	                  docVenTes.setAnnoBolla(annoBolla);
	                  docVenTes.setDataBolla(dataBolla);
	                  try {
	                    //Fix 18448 - inizio
	                    beforeSaveErroriPers(docVenTes);
	                    //Fix 18448 - fine
	                    docVenTes.setRicalcolaTrasporti(true);//Fix16001 RA
	                    int rc = docVenTes.save();
	                    if (rc < 0) {
	                      output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " errore = " + rc);
	                    }
	                  }
	                  catch (SQLException e) {
	                    output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " verificatasi eccezione");
	                    e.printStackTrace(Trace.excStream);
	                  }
	                }
	                }//Fix 24719
	
	                int rc = testataBolla.delete();
	                ret = false;
	                if (rc > 0) {
	                  if (testataBolla.getRptDdtSdt() != null) {
	                    int rct = testataBolla.getRptDdtSdt().delete();
	                    if (rct > 0) {
	                      rc += rct;
	                    }
	                  }
	                  iContatoreTestate--;
	                  contatoreAvanzato = false;
	                  ConnectionManager.commit();
	                }
	                //Fix 24719 inizio
	                if(ptVen.isAccorpamentoDDT() && !isStampaSingola)
	                  break;
	                //Fix 24719 fine
	              }
	  			  // Fix 19639 inizio
	  			  else {
	  				   //getChiaviLavorati().add(getKeyDocFormatatto(docVenTes.getKey()));//Fix 26807
	  				   riempiChiaviLavorati();//Fix 26807
	  			  }
	  			  // Fix 19639 fine
	            }
	            else if (getAzione() == ReportDdtBollaTestata.RIS_COL) {
	              docVenTes.setRicalcolaTrasporti(true);//Fix16001 RA
	              docVenTes.setUserData(testataBolla.getBatchJobId()+"");//Fix 24719
	              int rc = docVenTes.save();
	              if (rc < 0) {
	                ConnectionManager.rollback();
	                output.println("<Aggiornamento del documento " + docVenTes.getKey() + " non riuscito (codice errore " + rc + ")");
	              }
	  			  // Fix 19639 inizio
	  			  //getChiaviLavorati().add(getKeyDocFormatatto(docVenTes.getKey()));//Fix 26807
	              riempiChiaviLavorati();//Fix 26807
	  			  // Fix 19639 fine
	            }
	  			// Fix 19639 inizio
	  			else if(getAzione() == ReportDdtBollaTestata.PRESTAMPA) {
	  				//getChiaviLavorati().add(getKeyDocFormatatto(docVenTes.getKey()));//Fix 26807
	  				riempiChiaviLavorati();//Fix 26807
	  			}
	  			// Fix 19639 fine
	        //Fix 24719 inizio    
	        if(isUltimoDoc){
	          int rc = 0;
              if (okConvalidaDocsDDT) {//Fix 30719
	          if(getAzione() == ReportDdtBollaTestata.RISTAMPA || getAzione() == ReportDdtBollaTestata.RIS_COL){
	        	  
	        	  
	        	  DdtTes ddtTes = (DdtTes)Factory.createObject(DdtTes.class);
	        	  ddtTes.setKey(ddtTestata.getKey());
	        	  ddtTes.setDeepRetrieveEnabled(true);
	        	  boolean esist = ddtTes.retrieve();
	        	  
	        	  if(!esist)
		          		rc = ddtTestata.save();
	        	  //else if (ddtTes != null && ( ddtTes.getStpBolla() == StatoAttivita.DA_RIESEGUIRE)){//Fix 32937
	        	  else if (ddtTes != null && ( ddtTes.getStpBolla() == StatoAttivita.DA_RIESEGUIRE || (ddtTes.getStpBolla() == StatoAttivita.ESEGUITO && getAzione() == ReportDdtBollaTestata.RIS_COL))){//Fix 32937
	        		  int d = ddtTes.delete();
	        		  rc = ddtTestata.save();
	        	  }	    
	        	  //32011 inizio
	        	  else {
	        		  updateDatiBatchDdtTes(ddtTestata);
	        	  }
	        	  //32011 fine
	          }
	          else if(ddtTestata != null)//In caso di prestampa non viene creato il DdtTestata
	              rc = ddtTestata.save();
	           
	          if(rc>0)
	        	  gestioneLogAttivita();
	          }//Fix 30719
	        //Fix 24719	fine  
	          s = availableReport.getWhereCondition();
	          generaPDFPerECommerce(s);
	
	          ConnectionManager.commit();
	        }//Fix 24719
	          isPrimaDoc = false; //Fix 27098
        
          	  gestioneOutputBatchPers(docVenTes);	//Fix 28124
        
	          }
	        }
        }
        
        //Fix 24719 inizio
        //if ((isDocDgtEnabled() || isSSDEnabled()) && !isStampaSingola && !testataBolla.getDocsAccList().isEmpty()) {//Fix 26807
        if ((isDocDgtEnabled() || isSSDEnabled()) && !isStampaSingola && testataBolla != null && !testataBolla.getDocsAccList().isEmpty()) {//Fix 26807
          ArrayList lista = new ArrayList();
          Iterator iter = testataBolla.getDocsAccList().iterator();
          while(iter.hasNext()){
            DocumentoVendita docVen = (DocumentoVendita)iter.next();
            lista.add(docVen.getKey());
          }
          String chiaveDDT = KeyHelper.buildObjectKey(new String[]{getIdAzienda().trim(),testataBolla.getIdAnnoDoc().trim(),testataBolla.getIdNumeroDoc().trim()});
          getChiaviEntitaPerFattura().put(chiaveDDT, lista);//Fix 37720
          //iChiaviEntitaPerFattura.put(chiaveDDT, lista);
        }
        keysDoc = null;
       }
       //Fix 24719 fine
      }
      catch (BatchStoppedException ex) {
        throw ex;
      }
      catch (Throwable t) {
        if (contatoreAvanzato) {
          iContatoreTestate--;
        }
        if (numeratoreAssegnato) {
          controllaRipristinoNumeratore(iNumeratoreBolla);
        }
        if (docVenTes != null)
          output.println("Eccezione durante la stampa del documento " + docVenTes.getNumeroDocumento());
        output.println("Stampa dei report fallita");
        t.printStackTrace(output);
        try {
          ConnectionManager.rollback();
          output.println("Finita stampa dei report");
          return false;
        }
        catch (SQLException e) {
          output.println("Fallita anche la rollback: forse è meglio spegnere il server");
          e.printStackTrace(output);
          output.println("Finita stampa dei report");
          return false;
        }
      }
      finally {
        output.println("Sono state stampate le bolle di " + iContatoreTestate + " documenti.");
        //Fix 30841 Inizio
        boolean rc = deleteAvailableReportSeNecessario();
        if (!rc) return false;
        rc = deleteAvailableReportGRDSeNecessario();
        if (!rc) return false;
        /*
        if (iContatoreTestate == 0) {
          try {
            //int rc = cancellaAvailableReport();//Fix 21492
            int rc = availableReport.delete();//Fix 21492
            if (rc >= 0){
              ConnectionManager.commit();
              reportNr--;//Fix 21492
            }
            else
              ConnectionManager.rollback();
            //return false;//Fix 21492
          }
          catch (Exception e) {
            e.printStackTrace(Trace.excStream);
            return false;
          }
        }
        */
        //Fix 30841 Fine        

        return ret;
      }
    }

/*lingua = linguaDefault;

         output.println("SELECT * FROM "+ SystemParam.getSchema("THIP") +"DOC_VEN_TES WHERE " + myWhere + " ORDER BY " + myOrderBy);

//       fix 6642 >
         //Vector docVenTesVect = DocumentoVendita.retrieveList(DocumentoVendita.class.getName(), myWhere, myOrderBy, false);

         List keysDoc = this.recuperaKeysDocumenti(myWhere, myOrderBy);
         // fix 6916
         /*
      if (!keysDoc.isEmpty()) {
        docVenTes = (DocumentoVendita)Factory.createObject(DocumentoVendita.class);
      }
          */
         // fine fix 6916

//       for(int i = 0; i < docVenTesVect.size(); i++){
         /*for(int i = 0; i < keysDoc.size(); i++){
            // Fix 8920 ini
            contatoreAvanzato = false;
            numeratoreAssegnato = false;
            // Fix 8920 fin
            iContatoreRighe = 0;

            String keyDoc = (String)keysDoc.get(i);
            // Fix 8920 ini
            output.println("\n++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
            output.println("\nDOCUMENTO PROCESSATO DI CHIAVE " + keyDoc);
            output.println("\nDATA E ORA: " + TimeUtils.getCurrentTimestamp().toString());
            // Fix 8920 fin
            // fix 6916
            docVenTes = (DocumentoVendita)Factory.createObject(DocumentoVendita.class);
            // fine fix 6916
            docVenTes.setKey(keyDoc);//(DocumentoVendita) docVenTesVect.elementAt(i);
            boolean isOk = docVenTes.retrieve();
//          docVenTes = (DocumentoVendita)docVenTesVect.elementAt(i);
//------------------------------Fix 11723

                                15251?
                                if( getAzione() == ReportDdtBollaTestata.STAMPA && (docVenTes.getCliente().getBloccoEvasione() != null
                                   && docVenTes.getCliente().getBloccoEvasione().getTipoBlocco() == DocEvaVen.BL_AMMINISTRATIVO))
                                {
                                  output.println(ResourceLoader.getString(FILE_PROPERTIES, "NoDocs")+" --- "+docVenTes.getKey());
                                  output.println("\n");
                                  continue;
                                }
                                //Fine 11723
            //...FIX 1483 inizio
            //...Se il documento non ha righe non salvo l'availableReport.
            List docVenRigIt = new ArrayList();
            if (isOk) {
               docVenRigIt = docVenTes.getRigheOrdinate(); //...FIX 1860
            }
            if(isOk && !docVenRigIt.isEmpty()) {
//             fix 6642 <
               iContatoreTestate++; //...LP 2059
               // Fix 8920 ini
               contatoreAvanzato = true;
               // Fix 8920 fin
//             MG FIX 2693
//             if (availableReport == null) {
//             job.setReportCounter((short)0);
//             availableReport = createNewReport(getReportId());
//             setPrintToolInterface((PrintingToolInterface)Factory.createObject(CrystalReportsInterface.class));
//             Modifica EXP_OB ini
//             String s = printToolInterface.generateDefaultWhereCondition(availableReport, ReportDdtBollaTestataTM.getInstance());
//             s = "";
//             s = printToolInterface.generateDefaultWhereCondition(availableReport, ReportDdtBollaTestataTM.getInstance());
//             Modifica EXP_OB fin
//             availableReport.setWhereCondition(s);
//             int rc = availableReport.save();
               int rcAvRep = 0;
               try {
                  rcAvRep = creaAvailableReport();
                  if (rcAvRep > 0)
                     ConnectionManager.commit();
               } catch(Exception e) {
                  throw e;
               }
//             MG FIX 2693

//...Creo un oggetto di tipo ReportDdtBollaTestata //...PTF 1170
               testataBolla = (ReportDdtBollaTestata)Factory.createObject(ReportDdtBollaTestata.class.getName());
               boolean assegnatoProgressivo = false;

//             MG FIX 3582
               String numBollaProgr = null;
               String numBollaFormattato = null;
               java.sql.Date dataBolla = null;
               String annoBolla = null;
//             MG FIX 3582

               //...Imposto la lingua in cui deve avvenire la stampa
               if(getStampaInLingua() && docVenTes.getLingua() != null)
                  lingua = docVenTes.getLingua().getId();

               //...per impostare la lingua delle etichette dell'rpt
               if(i == 0) {
                  setPropertiesLblLanguage(lingua);
                  updateJobParameters();
               }

               //...Devo aggiornare DOC_VEN_TES solo se l'azione è STAMPA
               if(getAzione() == ReportDdtBollaTestata.STAMPA) {
                  docVenTes.setBollaStampata(StatoAttivita.ESEGUITO);
//                MG FIX 2187
                  if ((docVenTes.getNumeroBolla() == null || docVenTes.getNumeroBolla().equals(""))) {
//                   MG FIX 2187
                     if(getDataStampa() != null)
                        docVenTes.setDataBolla(getDataStampa());
                     else
                        docVenTes.setDataBolla(TimeUtils.getCurrentDate());
                  }

                  //...Se DataBolla cade nel periodo di esenzione fissato sul Cliente-Contabile si deve
                  //...forzare su DOC_VEN_TES l'assoggettamentoIva con il valore dell'assoggettamento di
                  //...esenzione codificato su Cliente-Vendita
//                MG FIX 10728 inizio
//                if(docVenTes.getCliente().getCliente().getValDichIntento().checkValidity(docVenTes.getDataBolla())) {
                  ClienteVendita clienteDichIntento = getClienteFatturazione(docVenTes);
                  if(clienteDichIntento.getCliente().getValDichIntento().checkValidity(docVenTes.getDataBolla())) {
                     AssoggettamentoIVA assogg = clienteDichIntento.getAssoggettamentoIVA();
//                   MG FIX 10728 fine
                     if (assogg != null)
                        docVenTes.setAssoggettamentoIVA(assogg);
                  }

                  //...Imposto il numero della bolla in base al numeratore indicato nella testata
                  iNumeratoreBolla = (NumeratoreHandler) Factory.createObject(NumeratoreHandler.class);;
                  iNumeratoreBolla.setOwner(docVenTes);
                  iNumeratoreBolla.setNumeratore(docVenTes.getNumeratoreBolla());
                  iNumeratoreBolla.setIdAzienda(docVenTes.getIdAzienda());
                  iNumeratoreBolla.setIdNumeratore(docVenTes.getIdNumBolle());
                  iNumeratoreBolla.setIdSerie(docVenTes.getIdSerieNumBolle());
//                MG FIX 2187
                  if (docVenTes.getNumeroBolla() != null && !docVenTes.getNumeroBolla().equals("")) {
                     iNumeratoreBolla.setDataDocumento(docVenTes.getDataBolla());
                     docVenTes.setAnnoBolla(iNumeratoreBolla.getAnno());
                     String numeroBollaFmt = iNumeratoreBolla.buildIdProgressivoFormattato(
                           docVenTes.getAnnoBolla(),docVenTes.getIdSerieNumBolle(),
                           docVenTes.getIdSottoSerieBolla(),docVenTes.getNumeroBolla().substring(4));
                     docVenTes.setNumeroBollaFormattato(numeroBollaFmt);

//                   MG FIX 2783
if (!ReportDdtBollaBatch.controllaProgressivo(docVenTes)) {
   output.println("\n*** ERRORE IN STAMPA DOCUMENTO " + docVenTes.getNumeroDocumentoFormattato() + " ***");
   output.println("*** PROGRESSIVO BOLLA " + docVenTes.getNumeroBolla() + " GIA IN USO ***");
   output.println("*** BOLLA NON STAMPATA");
   iContatoreTestate--;
   ret = false; //Fix 7987 PM
   continue;
}
//MG FIX 2783

                  }
                  else {
//                   MG FIX 2187
                     iNumeratoreBolla.setDataDocumento(getDataStampa());
                     docVenTes.setAnnoBolla(iNumeratoreBolla.getAnno());
                     docVenTes.setNumeroBolla(iNumeratoreBolla.getIdProgressivo());
                     docVenTes.setNumeroBollaFormattato(iNumeratoreBolla.getIdProgressivoFormattato());
                     // Fix 8920 ini
                     numeratoreAssegnato = true;
                     // Fix 8920 ini
//                   MG FIX 2783
                     if (!ReportDdtBollaBatch.controllaProgressivo(docVenTes)) {
                        output.println("\n*** ERRORE IN STAMPA DOCUMENTO " + docVenTes.getNumeroDocumentoFormattato() + " ***");
                        output.println("*** PROGRESSIVO BOLLA " + docVenTes.getNumeroBolla() + " GIA IN USO ***");
                        // provo con un nuovo progressivo : è necessario resettare anno
                        // e numero su NumeratoreHandler e poi riinizializzare tutto per innescare il meccanismo
                        // di assegnamento di un nuovo progressivo
                        iNumeratoreBolla.setAnno(null);
                        iNumeratoreBolla.setIdProgressivo(null);
                        iNumeratoreBolla.setIdProgressivoFormattato(null);
                        iNumeratoreBolla.setNumero(null);
                        docVenTes.setNumeroBolla(iNumeratoreBolla.getIdProgressivo());
                        docVenTes.setNumeroBollaFormattato(iNumeratoreBolla.getIdProgressivoFormattato());
                        if (!ReportDdtBollaBatch.controllaProgressivo(docVenTes)) {
                           output.println("\n*** ERRORE IN STAMPA DOCUMENTO " + docVenTes.getNumeroDocumentoFormattato() + " ***");
                           output.println("*** PROGRESSIVO BOLLA " + docVenTes.getNumeroBolla() + " GIA IN USO ***");
                           output.println("*** BOLLA NON STAMPATA");
                           iContatoreTestate--;
                           ret = false; //Fix 7987 PM
                           continue;
                        }
                     }
//                   MG FIX 2783
//                   MG FIX 2344
                     assegnatoProgressivo = true;
//                   MG FIX 2344

                  }
               }

               //...Se l'azione è ristampa, allora aggiorno solo la data della bolla
               else if(getAzione() == ReportDdtBollaTestata.RISTAMPA) {
                  docVenTes.setDataBolla(getDataStampa());
               }

//             MG FIX 3582 : comunque siano stati assegnati i dati identif.della bolla, li metto da parte
               numBollaProgr = docVenTes.getNumeroBolla();
               numBollaFormattato = docVenTes.getNumeroBollaFormattato();
               annoBolla = docVenTes.getAnnoBolla();
               dataBolla = docVenTes.getDataBolla();
//             MG FIX 3582


               //...Se il documento è stampato singolarmente riporto sulla testata
               //...quello che viene indicato nel tabbed spedizioni
               if(isStampaSingola){
//                Fix 4094 BP ini...
                  riportaSpedSuDoc();
                  /*
            docVenTes.setIdCauTrasporto(getIdCauTrasporto());
            docVenTes.setDescrCausaleTrasporto(getDescrCausaleTrasporto());
            docVenTes.setIdModSpedizione(getIdModSpedizione());
            docVenTes.setDescrModalitaSpedizione(getDescrModalitaSpedizione());
            docVenTes.setIdModConsegna(getIdModConsegna());
            docVenTes.setDescrModalitaConsegna(getDescrModalitaConsegna());
            docVenTes.setIdAspettoEsn(getIdAspettoEsn());
            docVenTes.setDescrAspettoEsteriore(getDescrAspettoEsteriore());
            docVenTes.setIdVettore1(getIdVettore1());
            docVenTes.setDescrVettore1(getDescrVettore1());
            docVenTes.setIdVettore2(getIdVettore2());
            docVenTes.setDescrVettore2(getDescrVettore2());
            docVenTes.setIdVettore3(getIdVettore3());
            docVenTes.setDescrVettore3(getDescrVettore3());
            docVenTes.setNumeroColli(getNumeroColli());
            docVenTes.setPesoLordo(getPesoLordo());
            docVenTes.setPesoNetto(getPesoNetto());
            docVenTes.setDataInizioTrasporto(getDataInizioTrasporto()); //...FIX 1582
            docVenTes.setOraInizioTrasporto(getOraInizioTrasporto()); //...FIX 1582
            //...FIX 1634 inizio
            docVenTes.setIdAnagrafico(getIdAnagrafico());
            docVenTes.setIdSequenzaInd(getIdSequenzaInd());
            docVenTes.setIdDenAbt(getIdDenAbt());
            docVenTes.setIndirizzoDestinatario(getIndirizzoDestinatario());
            docVenTes.setRagioneSocaleDest(getRagioneSocaleDest());
            docVenTes.setLocalitaDestinatario(getLocalitaDestinatario());
            docVenTes.setCAPDestinatario(getCAPDestinatario()); //...FIX 1833
            docVenTes.setIdNazioneDen(getIdNazioneDen());
            docVenTes.setIdProvinciaDen(getIdProvinciaDen());
            //...FIX 1634 fine
                   */
//                Fix 4094 BP fine.
              // }

//             IT FIX 3210 - Inizio
              /* if (isDocDgtEnabled()) {
                  String key = KeyHelper.buildObjectKey(new String[]{getIdAzienda(),getReportId()});
                  DescrittoreStampaDgt descrStpDgt = DescrittoreStampaDgt.elementWithKey(key,PersistentObject.NO_LOCK);
                  if (descrStpDgt != null && descrStpDgt.getTipoDocumentoDigitale().isScannerizzazione()) {
                     CreaDocumentoDigitale cDocDgt = (CreaDocumentoDigitale)Factory.createObject("it.thera.thip.base.documentoDgt.CreaDocumentoDigitale");
                     //Carico dati per la classificazione
                     cDocDgt.initialize(descrStpDgt);
                     cDocDgt.setAnnoDoc(docVenTes.getAnnoBolla());
                     cDocDgt.setNumeroDoc(docVenTes.getNumeroBolla());
                     cDocDgt.setDataDoc(docVenTes.getDataBolla());
                     cDocDgt.setIdCliente(docVenTes.getIdCliente());
                     cDocDgt.setIdAgente(docVenTes.getIdAgente());
                     cDocDgt.setIdComessa(docVenTes.getIdCommessa());
                    //Fix 15475 inizio
                try {
                  String idEntita = Entity.findEntityId(docVenTes);
                  String chiaveEntita = KeyHelper.buildObjectKey(new String[] {docVenTes.getIdAzienda().trim(), docVenTes.getAnnoDocumento().trim(), docVenTes.getNumeroDocumento().trim()});

                  cDocDgt.setIdEntita(idEntita);
                  cDocDgt.setChiaveEntita(chiaveEntita);
                }
                catch (SQLException ex) {
                  ex.printStackTrace(Trace.excStream);
                }//fine 15475
                     //Creo documento
                     DocumentoDigitale d = cDocDgt.creaDocumentoDigitale();
                     if (d != null) {
                        String codDocDgt = "000000000" + d.getIdDocumentoDgt().toString();
                        codDocDgt = codDocDgt.substring(codDocDgt.length()-9, codDocDgt.length());
                        String versioneDocDgt = "00" + d.getIdVersione().toString();
                        versioneDocDgt = versioneDocDgt.substring(versioneDocDgt.length()-2, versioneDocDgt.length());
                        iBarcode = "P"+codDocDgt+versioneDocDgt;
                     }
                  }
               }
//             IT FIX 3210 - Fine


               riempiReportDdtBollaTestata(docVenTes, iContatoreTestate, iBarcode);//Mod.3210
//             MG FIX 2831
               String numOrdCorr = "";
               String annoOrdCorr = "";
               ordVenTes = null;
//             MG FIX 2831

               int j = 0;
               for (int k = 0; k < docVenRigIt.size(); k++) {
                  DocumentoVenditaRiga docVenRiga = (DocumentoVenditaRiga)docVenRigIt.get(k);
//                MG FIX 2831
                  // inserisco la riga riferimento ordine se la riga corrente deriva da un ordine o
                  // se non deriva da un ordine e non è la prima riga della bolla (in questo caso
                  // la riga rif.ordine porta la dicitura "Riga integrazione ordine"
                  String annoOrdRiga = docVenRiga.getRAnnoOrd();
                  String numOrdRiga = docVenRiga.getRNumeroOrd();
                  if ((numOrdRiga == null && !numOrdCorr.equals("")) ||
                        (numOrdRiga != null && annoOrdRiga != null &&
                              (!annoOrdRiga.equals(annoOrdCorr) || !numOrdRiga.equals(numOrdCorr)))) {
                     //cambio ordine ...
                     ordVenTes = getOrdineRiga(docVenRiga);
                     riempiReportDdtBollaRigaRifOrdine(docVenRiga, iContatoreTestate);
                     annoOrdCorr = (annoOrdRiga != null) ? annoOrdRiga : "";
                     numOrdCorr = (numOrdRiga != null) ? numOrdRiga : "";
                     j++;
                  }
//                MG FIX 2831

                  //...Devo aggiornare DOC_VEN_RIG solo se l'azione è STAMPA
                  if(getAzione() == ReportDdtBollaTestata.STAMPA) {
                     docVenRiga.setDataBolla(docVenTes.getDataBolla());
                     docVenRiga.setNumeroBolla(docVenTes.getNumeroBolla());
                  }

                  riempiReportDdtBollaRigaPrimaria(docVenRiga, docVenTes, iContatoreTestate);
                  j++;
               }

               //...chiamo metodo che aggiorna il magazzino eseguendo la convalida
               //...LP 2059 inizio
               if(getAzione() == ReportDdtBollaTestata.STAMPA || getAzione() == ReportDdtBollaTestata.RISTAMPA) {
                  List errori = aggiornaRegistazioniMagazzino(docVenTes);
                  Iterator iter = errori.iterator();
                  boolean okConvalida = true;
                  // Fix 8920 ini
                  boolean presenteErrore = GestoreDocumenti.getInstance().isPresenteErrore(errori);
                  if (!presenteErrore && !errori.isEmpty()) {
                     this.isCompletatoConWarning = true;
                  }
                  // Fix 8920 fin
                  while (iter.hasNext()){
                     if(okConvalida && presenteErrore) { // Fix 8920
                        output.println("\n*** ERRORE NELLA CONVALIDA DEL DOCUMENTO "+ docVenTes.getNumeroDocumento() + " ***");
                        output.println("    <Registrazioni di magazzino aggiornate con "+ errori.size()+ " errori>");
                        okConvalida = false;
                     }
                     ErrorMessage err = (ErrorMessage)iter.next();
                     output.println("      <Errore: " + err.getLongText()+">");
                  }


                  //...Se nella convalida ci sono stati errori eseghuo la regressione e cancello
                  //...la riga appena creata nella tabella RPT_DDTBOL_TES (in cascade con le righe)
                  if (errori.size() > 0 && presenteErrore){ // Fix 8920
                     output.println("      <ERRORE IN CONVALIDA DEL DOCUMENTO>\n");

//                   MG FIX 3582
                     // cerco di ripristinare il progressivo
                     if (assegnatoProgressivo) {
//                      MG FIX 2344
                        boolean ripristino = ripristinaProgressivo(iNumeratoreBolla);
                        // Fix 8920 ini
                        numeratoreAssegnato = false;
                        // Fix 8920 fin
                        if (ripristino){
                           // Fix 8920 ini
                           //output.println(
                           //    "      <Numeratore del documento ripristinato correttamente.>\n");
                           output.println(
                                 "      <Numeratore del documento ripristinato correttamente. Numero "+numBollaProgr+">\n");
                           // Fix 8920 fin
                        }
                        else
                           output.println("      <ERRORE NEL RIPRISTINO DEL NUMERATORE DEL DOCUMENTO (Numero perso = "+numBollaProgr+">\n");
//                      MG FIX 2344
                        if (ripristino) {
                           // resetto il numero di bolla sul documento
                           docVenTes.setNumeroBolla(null);
                           docVenTes.setNumeroBollaFormattato(null);
                           docVenTes.setAnnoBolla(null);
                           docVenTes.setDataBolla(null);
                           numBollaProgr = docVenTes.getNumeroBolla();
                           numBollaFormattato = docVenTes.getNumeroBollaFormattato();
                           annoBolla = docVenTes.getAnnoBolla();
                           dataBolla = docVenTes.getDataBolla();
                        }
                     }
//                   MG FIX 3582
                     // eseguo la regressione
                     docVenTes.setBollaStampata(StatoAttivita.NO); //serve per eseguire la regressione
                     List errRegr = GestoreDocumenti.getInstance().regressione(docVenTes);

                     // segnalo eventuali errori in regressione
                     if (errRegr!=null && errRegr.size() > 0) {
                        output.println("      <ERRORE IN REGRESSIONE DEL DOCUMENTO>\n");
                        Iterator iterErrRegr = errRegr.iterator();
                        while (iterErrRegr.hasNext()) {
                           // Fix 8920 ini
                           //ErrorMessage err = (ErrorMessage)iter.next();
                           ErrorMessage err = (ErrorMessage)iterErrRegr.next();
                           // Fix 8920 fin
                           output.println("      <Errore: " + err.getLongText()+">");
                        }
//                      MG FIX 3582
                        // riassegno al documento i dati identificativi della bolla
                        docVenTes.setNumeroBolla(numBollaProgr);
                        docVenTes.setNumeroBollaFormattato(numBollaFormattato);
                        docVenTes.setAnnoBolla(annoBolla);
                        docVenTes.setDataBolla(dataBolla);
//                      MG FIX 3582
                        // per rendere nuovamente possibile la stampa del documento da GUI
                        docVenTes.setBollaStampata(StatoAttivita.NO);
                        try {
                           int rc = docVenTes.save();
                           if (rc < 0) {
                              output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " errore = " + rc);
                           }
                        } catch(SQLException e) {
                           output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " verificatasi eccezione");
                           e.printStackTrace();
                        }
                     }
//                   MG FIX 3582
                     if (docVenTes.getNumeroBolla() == null) {
                        // la regressione ha resettato i dati identificativi della bolla: li riassegno
                        // e salvo il documento
                        docVenTes.setNumeroBolla(numBollaProgr);
                        docVenTes.setNumeroBollaFormattato(numBollaFormattato);
                        docVenTes.setAnnoBolla(annoBolla);
                        docVenTes.setDataBolla(dataBolla);
                        try {
                           int rc = docVenTes.save();
                           if (rc < 0) {
                              output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " errore = " + rc);
                           }
                        } catch(SQLException e) {
                           output.println("Errore in regressioneDocumento - salvataggio testata del documento " + docVenTes.getKey() + " verificatasi eccezione");
                           // Fix 8920 ini
                           //e.printStackTrace();
                           e.printStackTrace(Trace.excStream);
                           // Fix 8920 fin
                        }
                     }
//                   MG FIX 3582

                     // cancellazione della testata bolla perchè la convalida non è andata a buon fine
                     int rc = testataBolla.delete();
                     ret = false; //Fix 7987 PM
                     if(rc > 0) {
                        //Fix 13863 Inizio
                        if (testataBolla.getRptDdtSdt()!=null)
                        {
                          int rct = testataBolla.getRptDdtSdt().delete();
                          if (rct > 0) {
                            rc += rct;
                          }
                        }
                        //Fix 13863 Fine
                        iContatoreTestate--;
                        // Fix 8920 ini
                        contatoreAvanzato = false;
                        // Fix 8920 fin
                        ConnectionManager.commit();
                     }
                  }
               }
               //...LP 2059 fine

               //...FIX 1634
               else if(getAzione() == ReportDdtBollaTestata.RIS_COL) {
                  int rc = docVenTes.save();
                  if (rc < 0) {
                     ConnectionManager.rollback();
                     output.println("<Aggiornamento del documento "+docVenTes.getKey()+" non riuscito (codice errore "+rc+")");
                  }
               }
//             Fix 5055 PM Inizio
               s = availableReport.getWhereCondition();
               generaPDFPerECommerce(s);
               /*
// Modifica EXP_OB ini
// Controllo se è un report da esportare vedendo se è presente
// il codice nella tabella DOC_OMNI
        DocOmni docOmni = new DocOmni();
        String[] docOmniKey = {Azienda.getAziendaCorrente(),
                               entity.getId(),
                               task.getId()};
        docOmni = DocOmni.elementWithKey(KeyHelper.buildObjectKey(docOmniKey), DocOmni.NO_LOCK);

        if (docOmni != null && docOmni.getStato() == 'V') {
//MG FIX 2693
          s = availableReport.getWhereCondition();
//MG FIX 2693
           String whereCondNew = s;
           printToolInterface.fillUserParams(getParameters());

           if(availableReport.getBatchJob().getRunnerClassName() != null && !availableReport.getBatchJob().getRunnerClassName().equals("")) {
             BatchRunnable classInstance = (BatchRunnable)Factory.createObject(availableReport.getBatchJob().getRunnerClassName());
             if (classInstance instanceof PrintRunnable) {
                printToolInterface.fillEnum(getEnums());
             }
           }

           CrystalReportsSettingTransformer docSettingTrasf = new CrystalReportsSettingTransformer();
           // Fix 3039 ini
           whereCondNew = whereCondNew + " AND " + docSettingTrasf.buildEqualsElement(ReportDdtBollaTestataTM.TABLE_NAME, ReportDdtBollaTestataTM.RIGA_JOB_ID, String.valueOf(testataBolla.getRigaJobId()));
           // Fix 3039 fin
           availableReport.setWhereCondition(whereCondNew);
           if (!availableReport.equals(null)) {
              inserisciDatiDocPdf(docOmni);
              ConnectionManager.commit();
           }
           availableReport.setWhereCondition(s);
          }
// Modifica EXP_OB fin
                */
//             Fix 5055 PM Fine

               /*ConnectionManager.commit();
            }
         }
      }
      // Fix 8920 ini
      catch(BatchStoppedException ex){
         throw ex;
      }
      catch (Throwable t) {
         if (contatoreAvanzato){
            iContatoreTestate--;
         }
         if (numeratoreAssegnato){
            controllaRipristinoNumeratore(iNumeratoreBolla);
         }
         // Fix 08920 fin
         if(docVenTes != null)
            output.println("Eccezione durante la stampa del documento " + docVenTes.getNumeroDocumento());
         output.println("Stampa dei report fallita");
         t.printStackTrace(output);
         try {
            ConnectionManager.rollback();
            output.println("Finita stampa dei report");
            return false;
         }
         catch (SQLException e) {
            output.println("Fallita anche la rollback: forse è meglio spegnere il server");
            e.printStackTrace(output);
            output.println("Finita stampa dei report");
            return false;
         }
      }
      //...LP 2059 inizio
      finally {
         output.println("Sono state stampate le bolle di "+ iContatoreTestate +" documenti.");
         if(iContatoreTestate == 0) {
            try {
//             MG FIX 2693
//             int rc = job.deleteAvailableReport();
               int rc = cancellaAvailableReport();
//             MG FIX 2693
               if(rc >= 0)
                  ConnectionManager.commit();
               else
                  ConnectionManager.rollback();
               return false;
            }
            catch(Exception e) {
               e.printStackTrace(Trace.excStream);
               return false;
            }
         }
         //return true; //Fix 7987 PM
         return ret;  //Fix 7987 PM
      }
      //...LP 2059 fine
   }*/
//Fix 14762 fine

   // Fix 08920 ini
   protected ErrorMessage controllaRipristinoNumeratore(NumeratoreHandler numeratoreBolla) {
      ErrorMessage err = null;
      if (numeratoreBolla != null) {
         String idAzienda = numeratoreBolla.getIdAzienda();
         String idAnnoBolla = null;
         try {
            idAnnoBolla = numeratoreBolla.getAnno();
         }
         catch (NumeratoreException ne) {
            // nulla;
         }
         String idNumeroBolla = numeratoreBolla.buildIdProgressivo(numeratoreBolla.getIdSerie(), numeratoreBolla.getIdSerie(), numeratoreBolla.getNumero().toString());
         String stmt = "SELECT " +
         DocumentoVenditaTM.ID_AZIENDA + "," +
         DocumentoVenditaTM.ID_ANNO_DOC + "," +
         DocumentoVenditaTM.ID_NUMERO_DOC +
         " FROM " + DocumentoVenditaTM.TABLE_NAME + " WHERE " +
         DocumentoVenditaTM.ID_AZIENDA + "= ? and " +
         DocumentoVenditaTM.ANNO_BOLLA + "= ? and " +
         DocumentoVenditaTM.NUMERO_BOLLA + " LIKE ? ";
         CachedStatement cs = new CachedStatement(stmt);
         ResultSet rs = null;
         try {
            PreparedStatement ps = cs.getStatement();
            Database db = ConnectionManager.getCurrentDatabase();
            db.setString(ps,1,idAzienda);
            db.setString(ps,2,idAnnoBolla);
            db.setString(ps,3,idNumeroBolla);
            rs = ps.executeQuery();
            boolean ripristina = true;
            rs = cs.executeQuery();
            if (rs.next()) {
               ripristina = false;
            }
            if (ripristina) {
               boolean ripristino = ripristinaProgressivo(numeratoreBolla);
               if (ripristino){
                  output.println(
                        "      <Numeratore del documento ripristinato correttamente. Numero "+idNumeroBolla+">\n");
               }
               else
                  output.println("      <ERRORE NEL RIPRISTINO DEL NUMERATORE DEL DOCUMENTO (Numero perso = "+idNumeroBolla+">\n");
            }
         }
         catch(BatchStoppedException ex){
            throw ex;
         }
         catch (Throwable t) {
            t.printStackTrace(Trace.excStream);
            //44468
            //err = new ErrorMessage("THIP_BS000", new String[] {t.getMessage()});
            err = new ErrorMessage("THIP_BS000", new String[]{ResourceLoader.getString("it.thera.thip.base.comuniVenAcq.resources.ComuniVenAcq", "MsgErr_CONTROLLA_RIP_NUM")+ idAzienda+"//"+idAnnoBolla+"//"+idNumeroBolla + " \n " + (t.getMessage() != null ? t.getMessage() : t.toString())});
            //468
         }
         finally {
            try {
               if (rs != null) {
                  rs.close();
               }
               cs.free();
            }
            catch (SQLException t){
               t.printStackTrace(Trace.excStream);
               //44468
               //err = new ErrorMessage("THIP_BS000", new String[] {t.getMessage()});
               err = new ErrorMessage("THIP_BS000", new String[]{ResourceLoader.getString("it.thera.thip.base.comuniVenAcq.resources.ComuniVenAcq", "MsgErr_CHISURA_RISORSA")+ idAzienda+"//"+idAnnoBolla+"//"+idNumeroBolla + " \n " + (t.getMessage() != null ? t.getMessage() : t.toString())});
               //4468
            }
         }
      }
      return err;
   }
   // Fix 08920 fin


   //Fix 4094 BP ini...
   public void riportaSpedSuDoc(){
      docVenTes.setIdCauTrasporto(getIdCauTrasporto());
      docVenTes.setDescrCausaleTrasporto(getDescrCausaleTrasporto());
      docVenTes.setIdModSpedizione(getIdModSpedizione());
      docVenTes.setDescrModalitaSpedizione(getDescrModalitaSpedizione());
      docVenTes.setIdModConsegna(getIdModConsegna());
      docVenTes.setDescrModalitaConsegna(getDescrModalitaConsegna());
      docVenTes.setIdAspettoEsn(getIdAspettoEsn());
      docVenTes.setDescrAspettoEsteriore(getDescrAspettoEsteriore());
      docVenTes.setIdVettore1(getIdVettore1());
      docVenTes.setDescrVettore1(getDescrVettore1());
   //fix 11267
      docVenTes.setTargaMezzo(getTargaMezzo());
      if(getDescrVettore1() != null || getDescrVettore1() != "")
      docVenTes = creaSchedaDiTraporto(docVenTes);
   //fine 11267
      docVenTes.setIdVettore2(getIdVettore2());
      docVenTes.setDescrVettore2(getDescrVettore2());
      docVenTes.setIdVettore3(getIdVettore3());
      docVenTes.setDescrVettore3(getDescrVettore3());
      docVenTes.setNumeroColli(getNumeroColli());
      //Fix 36008 inizio
      if(! ( Utils.areEqual(docVenTes.getVolume(), getVolume()) && 
    		 Utils.areEqual(docVenTes.getPesoLordo(),getPesoLordo()) && 
    		 Utils.areEqual(docVenTes.getPesoNetto(), getPesoNetto()))
    	)
    	  docVenTes.setSttRicPVPrimaStpBolla(false);
      else
    	  docVenTes.setSttRicPVPrimaStpBolla(docVenTes.isRicalcolaPesiEVolume());
     //Fix 36008 fine
      
      docVenTes.setPesoLordo(getPesoLordo());
      docVenTes.setPesoNetto(getPesoNetto());     
      docVenTes.setVolume(getVolume()); //Fix 13110
      //docVenTes.setSttRicPVPrimaStpBolla(docVenTes.isRicalcolaPesiEVolume());//Fix 25922 //Fix 36008
      docVenTes.setRicalcolaPesiEVolume(false); //Fix 12508
      docVenTes.setDataInizioTrasporto(getDataInizioTrasporto()); //...FIX 1582
      docVenTes.setOraInizioTrasporto(getOraInizioTrasporto()); //...FIX 1582
      docVenTes.setRicalcolaTrasporti(true); //Fix 12808
      //...FIX 1634 inizio
      docVenTes.setIdAnagrafico(getIdAnagrafico());
      docVenTes.setIdSequenzaInd(getIdSequenzaInd());
      docVenTes.setIdDenAbt(getIdDenAbt());
      docVenTes.setIndirizzoDestinatario(getIndirizzoDestinatario());
      docVenTes.setRagioneSocaleDest(getRagioneSocaleDest());
      docVenTes.setLocalitaDestinatario(getLocalitaDestinatario());
      docVenTes.setCAPDestinatario(getCAPDestinatario()); //...FIX 1833
      docVenTes.setIdNazioneDen(getIdNazioneDen());
      docVenTes.setIdProvinciaDen(getIdProvinciaDen());
      //...FIX 1634 fine
   }
// Fix 4094 BP fine.

// Fix 4094 BP fine.

  //fix 12965 ini
           public String getFormattedDescrVettore1()
             {

               if (getLengthDescrVettore()<5) return getDescrVettore1();
               String descrL= getDescrVettore1().substring(0,getDescrVettore1().lastIndexOf("\r\n"));
               String descrR= getDescrVettore1().substring(getDescrVettore1().lastIndexOf("\r\n"));
               String descr1=descrL.substring(0,descrL.lastIndexOf("\r\n"));
               String descr2=descrL.substring(descrL.lastIndexOf("\r\n")+2);
             return descr1+" "+descr2+descrR;
   }
   public int getLengthDescrVettore()
   {

     java.util.StringTokenizer tokenizer = new java.util.StringTokenizer(getDescrVettore1(),"\r\n");

       return tokenizer.countTokens();

   }
   // Fix 12965 fine

// MG FIX 2693
   protected int creaAvailableReport() throws Exception {
      int rc = 0;
      //if (availableReport == null) {//Fix 14762
         //job.setReportCounter((short)0);//Fix 14762
         //Fix 16198 inizio
         //job.setReportCounter((short) reportNr++);//Fix 14762
         reportNr++;
         //Fix 16198 fine

         availableReport = createNewReport(getReportId());
         availableReport.setLanguage(lingua);//Fix 14762
         setPrintToolInterface((PrintingToolInterface)Factory.createObject(CrystalReportsInterface.class));

         //Fix 5055 PM Inizio
         printToolInterface.fillUserParams(getParameters());
         printToolInterface.fillEnum(getEnums());
         //Fix 5055 PM Fine

         String s = "";
         s = printToolInterface.generateDefaultWhereCondition(availableReport, ReportDdtBollaTestataTM.getInstance());
         availableReport.setWhereCondition(s);
         try {
            rc = availableReport.save();
            if (rc < 0)
               throw new Exception("\n*** ERRORE " + rc + " IN SALVATAGGIO AVAILABLE REPORT DDT ***");
         } catch(SQLException e) {
            output.println("\n*** ECCEZIONE IN SALVATAGGIO AVAILABLE REPORT DDT ***");
            throw e;
         }
      //}//Fix 14762
      return rc;
   }

   protected int cancellaAvailableReport() throws SQLException{
      return job.deleteAvailableReport();
   }

// MG FIX 2693

   /**
    * ripristinaProgressivo
    * @param numeratoreBolla NumeratoreHandler
    * @return boolean
    * @throws Exception
    */
// ...LP 2059
   private static boolean ripristinaProgressivo(NumeratoreHandler numeratoreBolla) throws Exception{
      if (numeratoreBolla == null)
         return true;
      return NumeratoreHandler.ripristinaProgressivo(numeratoreBolla.getIdAzienda(),
            numeratoreBolla.getIdNumeratore(),
            numeratoreBolla.getIdSerie(),
            numeratoreBolla.getAnno(),
            numeratoreBolla.getNumero().intValue());
   }

   /**
    * @param docVenTes DocumentoVendita
    * @return List
    */
   public List aggiornaRegistazioniMagazzino(DocumentoVendita docVenTes) {
      try {
         GestoreDocumenti gdv = GestoreDocumenti.getInstance();
         docVenTes.setRicalcolaTrasporti(true);//Fix16001 RA
         docVenTes.setJobParameters("StampaBolla/"+testataBolla.getBatchJobId());//Fix 24719
         List list = gdv.convalida(docVenTes);
         //27284 inizio
         Gwtdo00f docECommerce = getDocECommerce();
         if(docECommerce != null && list != null && list.size() > 0) {
        	 salvaErroriECommerceConvalida(list, docECommerce);
           docECommerce.setStatoErrImp('1');
           docECommerce.save();
           //ConnectionManager.commit();
         }
         //27284 fine
         return list;
      }
      catch (Exception e) {
         e.printStackTrace(Trace.excStream);
         return null;
      }
   }

   /**Mod.4268
    * @param docVenTes DocumentoVendita
    * @param numTestata int
    * Vecchia signature
    */
   public void riempiReportDdtBollaTestata(DocumentoVendita docVenTes, int numTestata) {
      riempiReportDdtBollaTestata(docVenTes, numTestata, null);
   }


   /**
    * @param docVenTes DocumentoVendita
    * @param numTestata int
    * Nuova signature
    */
   public void riempiReportDdtBollaTestata(DocumentoVendita docVenTes, int numTestata, String iBarcode){ //Fix 3210
     PersDatiVen ptVen = PersDatiVen.getCurrentPersDatiVen();//Fix 24719
     if(isPrimaDoc){//Fix 24719
      //...Pagina 1
      testataBolla.setBatchJobId(getBatchJob().getBatchJobId());
      //testataBolla.setReportNr(1);//Fix 14762
      testataBolla.setReportNr(reportNr);//Fix 14762
      testataBolla.setRigaJobId(numTestata);
      testataBolla.setStatoAvanzamento(docVenTes.getStatoAvanzamento());
      testataBolla.setRAzienda(docVenTes.getIdAzienda());

      if(getAzione() == ReportDdtBollaTestata.PRESTAMPA) {
         testataBolla.setIdAnnoDoc(docVenTes.getAnnoDocumento());
         String num = "PR  " + numPrestampa++;
         testataBolla.setIdNumeroDoc(num);
         testataBolla.setDataDoc(getDataStampa());
         testataBolla.setNumeroDocFmt(num);
      }
      else {
         testataBolla.setIdAnnoDoc(docVenTes.getAnnoBolla());
         testataBolla.setIdNumeroDoc(docVenTes.getNumeroBolla());
         testataBolla.setDataDoc(docVenTes.getDataBolla());
         testataBolla.setNumeroDocFmt(docVenTes.getNumeroBollaFormattato());
      }

      //Fix 31084 inizio
      if (isStampaGrdAttivo())
      {
    	  testataBolla.setStampaGRD(true);
    	  esisteReportGRD = true;
      	  testataBolla.setIdBarcodeGRD(iBarcodeGRD);    	  
      }
      //Fix 31084 Fine
	  testataBolla.setIndirizzoEmailAzienda(getIndirizzoEmailAzienda()); // 31483

      testataBolla.setRAnagrafico(docVenTes.getIdAnagrafico());

      //...ATTENZIONE: Enum da impostare in base al tipo di documento (se ven o acq)
      testataBolla.setTipoClifor(ReportDdtBollaTestata.CLIENTE);

//    MG FIX 3885
      if (docVenTes.getIdCliente() != null){
         testataBolla.setCodClifor(docVenTes.getIdCliente());
         //Fix 4883 - inizio
//       testataBolla.fillDatiAnagraficiIntestatario(docVenTes.getCliente().getDatiAnagraficiValidiAl(docVenTes.getDataDocumento()),lingua);
//       MG FIX 5034
         //testataBolla.fillDatiAnagraficiIntestatario(docVenTes.getCliente().getDatiAnagraficiValidiAl(docVenTes.getDataFattura()),lingua);
         testataBolla.fillDatiAnagraficiIntestatario(docVenTes.getCliente().getDatiAnagraficiValidiAl(testataBolla.getDataDoc()),lingua);
//       MG FIX 5034
         //Fix 4883 - fine
      }
      fillDatiClienteDestSSD(docVenTes);//Fix 38184
//    MG FIX 3885
      testataBolla.setRDivisione(docVenTes.getIdDivisione());

      if(docVenTes.getCausale() != null){
         testataBolla.setRCauDoc(docVenTes.getIdCau());
         testataBolla.setDesCauDoc(getDescrizioneInLinguaCorrente(docVenTes.getCausale().getDescrizione()));
      }

      testataBolla.setWfClassId(docVenTes.getWfStatus().getWfClassId());
      testataBolla.setWfId(docVenTes.getWfStatus().getWfId());
      testataBolla.setWfNodeId(docVenTes.getWfStatus().getCurrentNodeId());
      testataBolla.setWfSubNodeId(docVenTes.getWfStatus().getCurrentSubNodeId());

      testataBolla.setRAnnoOrd(docVenTes.getRAnnoOrd());
      testataBolla.setRNumeroOrd(docVenTes.getRNumeroOrd());
      //Fix 19346 inizio
      if(docVenTes.getOrdineTestata() != null){
        testataBolla.setRAnnoOff(docVenTes.getOrdineTestata().getAnnoBozza());
        testataBolla.setRNumeroOff(docVenTes.getOrdineTestata().getNumeroBozza());
      }
      //Fix 19346 fine

      testataBolla.setNumOrdClifor(docVenTes.getNumeroOrdineIntestatario());
      testataBolla.setDataOrdClifor(docVenTes.getDataOrdineIntestatario());

      if(docVenTes.getCategoriaVenditaCliente() != null) {
         testataBolla.setRCatVenacq(docVenTes.getIdCatVenCli());
         testataBolla.setDesCatVenacq(getDescrizioneInLinguaCorrente(docVenTes.getCategoriaVenditaCliente().getDescrizione()));
      }

      testataBolla.setIdBarcode(iBarcode);//Mod.3210
      testataBolla.setNota(docVenTes.getNota());
      
      operazioniPrimoDocPers(docVenTes);	//Fix 34348
     }//Fix 24719
//    MG FIX 3188
      /*
    if (docVenTes.getCommentHandler() != null){
      testataBolla.setRGesCommenti(docVenTes.getCommentHandler().getId());
      String commenti = "";
      try {
        commenti = CommentService.getTrasformerCommentUses(docVenTes.getCommentHandler(), entity, task, "\n");
      } catch(Exception e) {e.printStackTrace();}
      testataBolla.setCommenti(commenti);
    }
       */
      try {
        //Fix 24719 inizio
        if (ptVen.getTipoPosCommBolla()!= PersDatiVen.TESTATA_PIEDE_BOLLA)
        {
          testataBolla.getDocsCommentiList().clear();
          testataBolla.getDocsCommentiPiedeList().clear();
        }
        testataBolla.riempiDocsCommentiList(docVenTes, entity, task, lingua);
        testataBolla.riempiDocsCommentiPiedeList(docVenTes, entity, task, lingua);

        if (isUltimoDoc &&  ptVen.getTipoPosCommBolla()== PersDatiVen.TESTATA_PIEDE_BOLLA)
          testataBolla.caricaCommenti();
        //testataBolla.caricaCommenti(docVenTes, entity, task, lingua);
        //Fix 24719 fine
      }
      catch(Exception e) {
         e.printStackTrace();
      }
//    MG FIX 3188

      if(isPrimaDoc){//Fix 24719
        testataBolla.setRDocumentoMm(docVenTes.getIdDocumentoMM());

      //...Pagina 2
      testataBolla.setRSequenzaInd(docVenTes.getIdSequenzaInd());

      fillClienteDestinatario(docVenTes, testataBolla);

//    MG FIX 3885
      if (docVenTes.getIdClienteFat() != null){
         testataBolla.setRCliforFat(docVenTes.getIdClienteFat());
         testataBolla.fillDatiAnagraficiFatturazione(docVenTes.getClienteFatturazione().getDatiAnagraficiValidiAl(docVenTes.getDataDocumento()), lingua);
      }
//    MG FIX 3885

      testataBolla.setDataConsegRcs(docVenTes.getDataConsegnaRichiesta());
      testataBolla.setDataConsegCfm(docVenTes.getDataConsegnaConfermata());

      if(docVenTes.getMagazzino() != null){
         testataBolla.setRMagazzino(docVenTes.getIdMagazzino());
         testataBolla.setDesMagazzino(getDescrizioneInLinguaCorrente(docVenTes.getMagazzino().getDescrizione()));
      }

      if(docVenTes.getMagazzinoTrasferimento() != null){
         testataBolla.setRMagazzinoTra(docVenTes.getIdMagazzinoTra());
         testataBolla.setDesMagazzinoTra(getDescrizioneInLinguaCorrente(docVenTes.getMagazzinoTrasferimento().getDescrizione()));
      }

      if(docVenTes.getCommessa() != null){
         testataBolla.setRCommessa(docVenTes.getIdCommessa());
         testataBolla.setDesCommessa(getDescrizioneInLinguaCorrente(docVenTes.getCommessa().getDescrizione()));
      }

      if(docVenTes.getCentroCosto() != null){
         testataBolla.setRCentroCosto(docVenTes.getIdCentroCosto());
         testataBolla.setDesCentroCosto(getDescrizioneInLinguaCorrente(docVenTes.getCentroCosto().getDescrizione()));
      }

      if(docVenTes.getFornitore() != null){
         testataBolla.setRFornitore(docVenTes.getIdFornitore());
//       MG FIX 2267
//testataBolla.setDesFornitore(docVenTes.getFornitore().getRagioneSociale());
         testataBolla.setDesFornitore(docVenTes.getFornitore().getDatiAnagraficiValidiAl(docVenTes.getDataDocumento()).getRagioneSocialeCompleta());
//       MG FIX 2267
      }

      if(docVenTes.getLingua() != null){
         testataBolla.setRLingua(docVenTes.getIdLingua());
         testataBolla.setDesLingua(docVenTes.getLingua().getDescription());
      }

      if(docVenTes.getZona() != null) {
         testataBolla.setRZona(docVenTes.getIdZona());
         testataBolla.setDesZona(getDescrizioneInLinguaCorrente(docVenTes.getZona().getDescrizione()));
      }

      testataBolla.setPriorita(docVenTes.getPriorita());

      if(docVenTes.getListinoPrezzi() != null) {
         testataBolla.setRListino(docVenTes.getIdListino());
         testataBolla.setDesListino(getDescrizioneInLinguaCorrente(docVenTes.getListinoPrezzi().getDescrizione()));
      }

      if(docVenTes.getValuta() != null) {
         testataBolla.setRValuta(docVenTes.getIdValuta());
         testataBolla.setDesValuta(getDescrizioneInLinguaCorrente(docVenTes.getValuta().getDescrizione()));
      }

      testataBolla.setFattoreCambi(docVenTes.getCambio());

      if(docVenTes.getAssoggettamentoIVA() != null) {
         testataBolla.setRAssogIva(docVenTes.getIdAssogIva());
         testataBolla.setDesAssogIva(getDescrizioneInLinguaCorrente(docVenTes.getAssoggettamentoIVA().getDescrizione()));
      }

      if(docVenTes.getModalitaPagamento() != null) {
         testataBolla.setRModPagamento(docVenTes.getIdModPagamento());
         testataBolla.setDesModPagamento(getDescrizioneInLinguaCorrente(docVenTes.getModalitaPagamento().getDescrizione()));
      }

      //...Pagina 3
      testataBolla.setDataInizioPag(docVenTes.getDataInizioPagamento());

      if(docVenTes.getIdentificativoBanca() != null) {
         testataBolla.setCodificaSia(docVenTes.getIdentificativoBanca().isCodificaSIA());
         testataBolla.setRAbi(docVenTes.getIdentificativoBanca().getIdABI());
         testataBolla.setRCab(docVenTes.getIdentificativoBanca().getIdCAB());
         testataBolla.setRBancaNonAbi(docVenTes.getIdentificativoBanca().getIdBancaNonABI());

         if(docVenTes.getIdentificativoBanca().isCodificaSIA()) {
            if(docVenTes.getIdentificativoBanca().getBancaABICAB() != null)
               testataBolla.setDesBancaAppoggio(getDescrizioneInLinguaCorrente(docVenTes.getIdentificativoBanca().getBancaABICAB().getDescrizione()));
         }
         else {
            if(docVenTes.getIdentificativoBanca().getBancaNonABICAB() != null)
               testataBolla.setDesBancaAppoggio(getDescrizioneInLinguaCorrente(docVenTes.getIdentificativoBanca().getBancaNonABICAB().getDescrizione()));
         }
         testataBolla.setNumContoCor(docVenTes.getContoCorrente());
      }

      testataBolla.setRSpesa1(docVenTes.getIdSpesa1());
      testataBolla.setRSpesa2(docVenTes.getIdSpesa2());
      testataBolla.setScontoModalita(docVenTes.getPrcScontoModalita());
      testataBolla.setScontoClifor(docVenTes.getPrcScontoIntestatario());

      if(docVenTes.getScontoTabellare() != null) {
         testataBolla.setRSconto(docVenTes.getIdSconto());
         testataBolla.setDesSconto(getDescrizioneInLinguaCorrente(docVenTes.getScontoTabellare().getDescrizione()));
      }

      testataBolla.setScontoFineFatt(docVenTes.getPrcScontoFineFattura());

      if(docVenTes.getAgente() != null) {
         testataBolla.setRAgente(docVenTes.getIdAgente());
         testataBolla.setDesAgente(docVenTes.getAgente().getDescription());
         testataBolla.setPvgAgente(docVenTes.getProvvigioneAgente());
      }

      if(docVenTes.getSubagente() != null) {
         testataBolla.setRAgenteSub(docVenTes.getIdAgenteSub());
         testataBolla.setDesAgenteSub(docVenTes.getSubagente().getDescription());
         testataBolla.setPvgAgenteSub(docVenTes.getProvvigioneSubagente());
      }

      //...FIX 1634 inizio
      if(isStampaSingola) {
         //...FIX 1818 inizio
         if(getModalitaSpedizione() != null){
            testataBolla.setRModSpedizione(getIdModSpedizione());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(getDescrModalitaSpedizione() != null &&
                  getModalitaSpedizione().getDescrizione() != null &&
                  !getDescrModalitaSpedizione().equals(getModalitaSpedizione().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesModSpediz(getDescrModalitaSpedizione());
            else
               testataBolla.setDesModSpediz(getDescrizioneInLinguaCorrente(getModalitaSpedizione().getDescrizione()));
         }
         else//Fix 35286
        	 testataBolla.setDesModSpediz(getDescrModalitaSpedizione());//Fix 35286

         if(getModalitaConsegna() != null){
            testataBolla.setRModConsegna(getIdModConsegna());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(getDescrModalitaConsegna() != null &&
                  getModalitaConsegna().getDescrizione() != null &&
                  !getDescrModalitaConsegna().equals(getModalitaConsegna().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesModConsegna(getDescrModalitaConsegna());
            else
               testataBolla.setDesModConsegna(getDescrizioneInLinguaCorrente(getModalitaConsegna().getDescrizione()));
         }
         else //Fix 35286
        	 testataBolla.setDesModConsegna(getDescrModalitaConsegna());//Fix 35286

         if(getAspettoEsteriore() != null){
            testataBolla.setRAspettoEsn(getIdAspettoEsn());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(getDescrAspettoEsteriore() != null &&
                  getAspettoEsteriore().getDescrizione() != null &&
                  !getDescrAspettoEsteriore().equals(getAspettoEsteriore().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesAspettoEsn(getDescrAspettoEsteriore());
            else
               testataBolla.setDesAspettoEsn(getDescrizioneInLinguaCorrente(getAspettoEsteriore().getDescrizione()));
         }
         else //Fix 35286
        	 testataBolla.setDesAspettoEsn(getDescrAspettoEsteriore());//Fix 35286

         if(getCausaleTrasporto() != null){
            testataBolla.setRCauTrasporto(getIdCauTrasporto());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(getDescrCausaleTrasporto() != null &&
                  getCausaleTrasporto().getDescrizione() != null &&
                  !getDescrCausaleTrasporto().equals(getCausaleTrasporto().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesCauTrasporto(getDescrCausaleTrasporto());
            else
               testataBolla.setDesCauTrasporto(getDescrizioneInLinguaCorrente(getCausaleTrasporto().getDescrizione()));
         }
         else //Fix 35286
        	 testataBolla.setDesCauTrasporto(getDescrCausaleTrasporto());//Fix 35286


         testataBolla.setVettore1(getIdVettore1());
         if(getDescrVettore1() != null && !getDescrVettore1().equals(""))
    // Fix 12965 ini
               //  testataBolla.setDesVettore1(getDescrVettore1());
                   testataBolla.setDesVettore1(getFormattedDescrVettore1());
               //Fix 12965 fine

         else if(getVettore1() != null)
            testataBolla.setDesVettore1(getVettore1().getRagioneSociale());

         testataBolla.setVettore2(getIdVettore2());
         if(getDescrVettore2() != null && !getDescrVettore2().equals(""))
            testataBolla.setDesVettore2(getDescrVettore2());
         else if(getVettore2() != null)
            testataBolla.setDesVettore2(getVettore2().getRagioneSociale());

         testataBolla.setVettore3(getIdVettore3());
         if(getDescrVettore3() != null && !getDescrVettore3().equals(""))
            testataBolla.setDesVettore3(getDescrVettore3());
         else if(getVettore3() != null)
            testataBolla.setDesVettore3(getVettore3().getRagioneSociale());
         //...FIX 1818 fine
//MG FUX 11265 inizio
                        if (getTargaMezzo() != null)
                          testataBolla.setTargaMezzo(getTargaMezzo());
//MG FIX 11265 fine
         testataBolla.setDataInizioTrp(getDataInizioTrasporto());
         testataBolla.setOraInizioTrp(getOraInizioTrasporto());
         testataBolla.setNumeroColli(getNumeroColli());
         testataBolla.setPesoLordo(getPesoLordo());
         testataBolla.setPesoNetto(getPesoNetto());
         testataBolla.setVolume(getVolume()); //Fix 13110
      }
      else {
         //...FIX 1818 inizio
         if(docVenTes.getModalitaSpedizione() != null){
            testataBolla.setRModSpedizione(docVenTes.getIdModSpedizione());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(docVenTes.getDescrModalitaSpedizione() != null &&
                  docVenTes.getModalitaSpedizione().getDescrizione() != null &&
                  !docVenTes.getDescrModalitaSpedizione().equals(docVenTes.getModalitaSpedizione().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesModSpediz(docVenTes.getDescrModalitaSpedizione());
            else
               testataBolla.setDesModSpediz(getDescrizioneInLinguaCorrente(docVenTes.getModalitaSpedizione().getDescrizione()));
         }
         else //Fix 35286
        	 testataBolla.setDesModSpediz(docVenTes.getDescrModalitaSpedizione());//Fix 35286
        	 

         if(docVenTes.getModalitaConsegna() != null){
            testataBolla.setRModConsegna(docVenTes.getIdModConsegna());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(docVenTes.getDescrModalitaConsegna() != null &&
                  docVenTes.getModalitaConsegna().getDescrizione() != null &&
                  !docVenTes.getDescrModalitaConsegna().equals(docVenTes.getModalitaConsegna().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesModConsegna(docVenTes.getDescrModalitaConsegna());
            else
               testataBolla.setDesModConsegna(getDescrizioneInLinguaCorrente(docVenTes.getModalitaConsegna().getDescrizione()));
         }
         else //Fix 35286
        	 testataBolla.setDesModConsegna(docVenTes.getDescrModalitaConsegna());//Fix 35286
         
         if(docVenTes.getAspettoEsteriore() != null){
            testataBolla.setRAspettoEsn(docVenTes.getIdAspettoEsn());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(docVenTes.getDescrAspettoEsteriore() != null &&
                  docVenTes.getAspettoEsteriore().getDescrizione() != null &&
                  !docVenTes.getDescrAspettoEsteriore().equals(docVenTes.getAspettoEsteriore().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesAspettoEsn(docVenTes.getDescrAspettoEsteriore());
            else
               testataBolla.setDesAspettoEsn(getDescrizioneInLinguaCorrente(docVenTes.getAspettoEsteriore().getDescrizione()));
         }
         else //Fix 35286
        	 testataBolla.setDesAspettoEsn(docVenTes.getDescrAspettoEsteriore());//Fix 35286

         if(docVenTes.getCausaleTrasporto() != null){
            testataBolla.setRCauTrasporto(docVenTes.getIdCauTrasporto());
            //...Se è stata indicata una descrizione apposita DIVERSA da quella standard utilizzo quella
            //...anziché quella in lingua. FIX02447 - DZ
            if(docVenTes.getDescrCausaleTrasporto() != null &&
                  docVenTes.getCausaleTrasporto().getDescrizione() != null &&
                  !docVenTes.getDescrCausaleTrasporto().equals(docVenTes.getCausaleTrasporto().getDescrizione().getDescrizione())) //...FIX 6816
               testataBolla.setDesCauTrasporto(docVenTes.getDescrCausaleTrasporto());
            else
               testataBolla.setDesCauTrasporto(getDescrizioneInLinguaCorrente(docVenTes.getCausaleTrasporto().getDescrizione()));
         }
         else //Fix 35286
        	 testataBolla.setDesCauTrasporto(docVenTes.getDescrCausaleTrasporto()); //Fix 35286

         testataBolla.setVettore1(docVenTes.getIdVettore1());
         if(docVenTes.getDescrVettore1() != null && !docVenTes.getDescrVettore1().equals(""))
            testataBolla.setDesVettore1(docVenTes.getDescrVettore1());
         else if(docVenTes.getVettore1() != null)
            testataBolla.setDesVettore1(docVenTes.getVettore1().getRagioneSociale());

         testataBolla.setVettore2(docVenTes.getIdVettore2());
         if(docVenTes.getDescrVettore2() != null && !docVenTes.getDescrVettore2().equals(""))
            testataBolla.setDesVettore2(docVenTes.getDescrVettore2());
         else if(docVenTes.getVettore2() != null)
            testataBolla.setDesVettore2(docVenTes.getVettore2().getRagioneSociale());

         testataBolla.setVettore3(docVenTes.getIdVettore3());
         if(docVenTes.getDescrVettore3() != null && !docVenTes.getDescrVettore3().equals(""))
            testataBolla.setDesVettore3(docVenTes.getDescrVettore3());
         else if(docVenTes.getVettore3() != null)
            testataBolla.setDesVettore3(docVenTes.getVettore3().getRagioneSociale());

//MG FIX 11265 inizio
                        testataBolla.setTargaMezzo(docVenTes.getTargaMezzo());
//MG FIX 11265 fine

//       testataBolla.setRModSpedizione(docVenTes.getIdModSpedizione());
//       testataBolla.setDesModSpediz(docVenTes.getDescrModalitaSpedizione());
//       testataBolla.setRModConsegna(docVenTes.getIdModConsegna());
//       testataBolla.setDesModConsegna(docVenTes.getDescrModalitaConsegna());
//       testataBolla.setRAspettoEsn(docVenTes.getIdAspettoEsn());
//       testataBolla.setDesAspettoEsn(docVenTes.getDescrAspettoEsteriore());
//       testataBolla.setRCauTrasporto(docVenTes.getIdCauTrasporto());
//       testataBolla.setDesCauTrasporto(docVenTes.getDescrCausaleTrasporto());
//       testataBolla.setVettore1(docVenTes.getIdVettore1());
//       testataBolla.setDesVettore1(docVenTes.getDescrVettore1());
//       testataBolla.setVettore2(docVenTes.getIdVettore2());
//       testataBolla.setDesVettore2(docVenTes.getDescrVettore2());
//       testataBolla.setVettore3(docVenTes.getIdVettore3());
//       testataBolla.setDesVettore3(docVenTes.getDescrVettore3());

         //...FIX 1818 fine

         if (docVenTes.getDataInizioTrasporto() != null)
            testataBolla.setDataInizioTrp(docVenTes.getDataInizioTrasporto());
         else
            testataBolla.setDataInizioTrp(getDataInizioTrasporto());

         if (docVenTes.getOraInizioTrasporto() != null)
            testataBolla.setOraInizioTrp(docVenTes.getOraInizioTrasporto());
         else
            testataBolla.setOraInizioTrp(getOraInizioTrasporto());

           //Fix 24719 inizio
          /*if (docVenTes.getNumeroColli() != 0)
            testataBolla.setNumeroColli(docVenTes.getNumeroColli());
          else
            testataBolla.setNumeroColli(getNumeroColli());

          if (docVenTes.getPesoLordo() != null)
            testataBolla.setPesoLordo(docVenTes.getPesoLordo());
          else
            testataBolla.setPesoLordo(getPesoLordo());

          if (docVenTes.getPesoNetto() != null)
            testataBolla.setPesoNetto(docVenTes.getPesoNetto());
          else
            testataBolla.setPesoNetto(getPesoNetto());
          //Fix 13110 inizio
          if (docVenTes.getVolume() != null)
            testataBolla.setVolume(docVenTes.getVolume());
          else
            testataBolla.setVolume(getVolume());
           */
          //Fix 24719 fine
         //Fix 13110 fine
      }
      //...FIX 1634 fine

      // Fix 1747
      if (testataBolla.getRCauTrasporto()==null || testataBolla.getRCauTrasporto().equals("") ){
         testataBolla.setRCauTrasporto(docVenTes.getIdCau());
      }//Fix 35286
      if (testataBolla.getDesCauTrasporto() == null || testataBolla.getDesCauTrasporto().equals("") ){//Fix 35286
         testataBolla.setDesCauTrasporto(getDescrizioneInLinguaCorrente(docVenTes.getCausale().getDescrizione()));
      }
      // Fine fix 1747

      testataBolla.setTipoBolla(docVenTes.getTipoBolla());
      testataBolla.setRNumBolle(docVenTes.getIdNumBolle());
      testataBolla.setRSerieNumBolle(docVenTes.getIdSerieNumBolle());

      //...Pagina 4
      testataBolla.setRNumFat(docVenTes.getIdNumFatture());
      testataBolla.setRSerieNumFat(docVenTes.getIdSerieNumFatture());

      // Fix 21388 inizio
      /*if (getAzione() == ReportDdtBollaTestata.STAMPA) {
         testataBolla.setDataBolla(docVenTes.getDataBolla());
         testataBolla.setNumeroBolla(docVenTes.getNumeroBolla());
      }
      else*/
      // Fix 21388 Fini
      if (getAzione() == ReportDdtBollaTestata.PRESTAMPA) {
         testataBolla.setDataBolla(getDataStampa());
         testataBolla.setNumeroBolla(docVenTes.getNumeroBolla());
      }
	  // Fix 21388 inizio
      else {
      	testataBolla.setDataBolla(docVenTes.getDataBolla());
      	testataBolla.setNumeroBolla(docVenTes.getNumeroBolla());
      }
      // Fix 21388 Fini

      testataBolla.setDataFattura(docVenTes.getDataFattura());
      testataBolla.setNumeroFattura(docVenTes.getNumeroFattura());

      testataBolla.setNumPraticaCon(docVenTes.getNumeroPraticaContabile());
      testataBolla.setNumPartitaCon(docVenTes.getNumeroPartitaContabile());

      if(docVenTes.getCadenzaConsegna() != null) {
         testataBolla.setRCadenzaCng(docVenTes.getIdCadenzaCng());
         testataBolla.setDesCadenzaCng(getDescrizioneInLinguaCorrente(docVenTes.getCadenzaConsegna().getDescrizione()));
      }

      if(docVenTes.getGiroConsegne() != null) {
         testataBolla.setRGiroConsegne(docVenTes.getIdGiroConsegne());
         testataBolla.setDesGiroConsegne(getDescrizioneInLinguaCorrente(docVenTes.getGiroConsegne().getDescrizione()));
      }

      if(docVenTes.getResponsabileVendite() != null) {
         testataBolla.setRResponVenacq(docVenTes.getIdResponVendite());
         testataBolla.setDesResponVenacq(getDescrizioneInLinguaCorrente(docVenTes.getResponsabileVendite().getDescrizione()));
      }

      if(docVenTes.getCategoriaContabile() != null) {
         testataBolla.setRCatContClifor(docVenTes.getIdCatContCli());
         testataBolla.setDesCatContClifo(getDescrizioneInLinguaCorrente(docVenTes.getCategoriaContabile().getDescrizione()));
      }

      testataBolla.setFlagRisUte1(docVenTes.getFlagRiservatoUtente1());
      testataBolla.setFlagRisUte2(docVenTes.getFlagRiservatoUtente2());
      testataBolla.setFlagRisUte3(docVenTes.getFlagRiservatoUtente3());
      testataBolla.setFlagRisUte4(docVenTes.getFlagRiservatoUtente4());
      testataBolla.setFlagRisUte5(docVenTes.getFlagRiservatoUtente5());

      testataBolla.setStringaRisUte1(docVenTes.getAlfanumRiservatoUtente1());
      //testataBolla.setStringaRisUte2(docVenTes.getAlfanumRiservatoUtente1()); //37767
      testataBolla.setStringaRisUte2(docVenTes.getAlfanumRiservatoUtente2());//37767

      testataBolla.setNumRisUte1(docVenTes.getNumeroRiservatoUtente1());
      testataBolla.setNumRisUte2(docVenTes.getNumeroRiservatoUtente2());

      testataBolla.setStpListaCtl(docVenTes.getStampaListaControllo());
      testataBolla.setStpPrebolla(docVenTes.getPrebollaStampata());
      testataBolla.setStpBolla(docVenTes.getBollaStampata());
      testataBolla.setSttLisCtlFat(docVenTes.getStatoListaCtlFatture());
      testataBolla.setStpPreFat(docVenTes.getStatoStampaFatProforma());
      testataBolla.setStpFattura(docVenTes.getStatoStampaFattura());
      testataBolla.setSttEmailBolla(docVenTes.getStatoEmailBolla());
      testataBolla.setSttFaxBolla(docVenTes.getStatoFaxBolla());
      testataBolla.setSttEmailFat(docVenTes.getStatoEmailFattura());
      testataBolla.setSttFaxFat(docVenTes.getStatoFaxFattura());
      testataBolla.setColOrdini(docVenTes.getCollegatoOrdini());
      testataBolla.setColMagazzino(docVenTes.getCollegatoAMagazzino());
      testataBolla.setColQualita(docVenTes.getCollegatoQualita());
      testataBolla.setColContabilita(docVenTes.getCollegatoContabilita());
      testataBolla.setColAnalitica(docVenTes.getCollegatoAnalitica());

      //...FIX 2026 inizio
      testataBolla.setCosDocumento(docVenTes.getCostoDocumento());
      testataBolla.setVlrDocumento(docVenTes.getValoreDocumento());
      testataBolla.setVlrImposta(docVenTes.getValoreImposta());
      testataBolla.setVlrTotDoc(docVenTes.getTotaleDocumento());
      //...FIX 2026 fine

      testataBolla.setStato(docVenTes.getDatiComuniEstesi().getStato());

      //...Pagina 5
      testataBolla.setRUtenteCrz(docVenTes.getDatiComuniEstesi().getIdUtenteCrz());
      testataBolla.setRUtenteAgg(docVenTes.getDatiComuniEstesi().getIdUtenteAgg());
      testataBolla.setTimestamp(docVenTes.getDatiComuniEstesi().getTimestamp());
      testataBolla.setTimestampAgg(docVenTes.getDatiComuniEstesi().getTimestampAgg());


      //MG FIX 03519 ini
      testataBolla = persRiempiReportDdtBollaTestata(docVenTes, testataBolla);
      //MG FIX 03519 fin
		//Fix 21144 inizio
		boolean isBeniDet =verificaGestioneBene(docVenTes);
		testataBolla.setGestBeniDeteriorabili(isBeniDet);
		//Fix 21144 fine

     //Fix 24719 inizio
      }
 	 // FIX 42335 Inizio
      else {
           testataBolla.setCosDocumento(null);
           testataBolla.setVlrDocumento(null);
           testataBolla.setVlrImposta(null);
           testataBolla.setVlrTotDoc(null);   
      }
      // FIX 42335 fine 

      if(!isStampaSingola)
        impostaDatiTrasporto(docVenTes);
      caricaAltriDatiTestata(docVenTes);//34036
      if (isUltimoDoc || isPrimaDoc) { //Fix 24719 fine
        try {
          int rc = testataBolla.save();
        //Fix 24719 inizio
          if(rc>0){
            if (isUltimoDoc)
              gestioneOutputBatch();
            riempiDDTTestata(testataBolla,docVenTes);
          }
          //Fix 24719 fine
        }
        catch (Exception e) {
          e.printStackTrace(Trace.excStream);
        }
      } //Fix 24719
      if (isUltimoDoc) //Fix 24719
        //MG FIX 11265 inizio: dati scheda di trasporto
        riempiDatiSchedaTrasporto(docVenTes.getSchedaDiTrasporto(), testataBolla);
        //MG FIX 11265 fine : dati scheda di trasporto
      
   }

	//Fix 21144 inizio
	public boolean verificaGestioneBene(DocumentoVendita docVenTes){
		//if(!PersDatiVen.getCurrentPersDatiVen().isGestBeniDeteriorabili()) return false;//Fix 23880
    if(!(PersDatiVen.getCurrentPersDatiVen().isGestBeniDeteriorabili()||docVenTes.isFattParzBeniDeteriorabili())) return false;  //Fix 23880
		List righePrimarie = docVenTes.getRigheOrdinate();
		Iterator iterator = righePrimarie.iterator();
		while (iterator.hasNext())
		{
			 DocumentoVenditaRiga docVenRiga = (DocumentoVenditaRiga) iterator.next();
            {
              if (docVenRiga.getTipoRiga() != TipoRiga.SPESE_MOV_VALORE){
				if(docVenRiga.getArticolo().getTipoBene()==Articolo.BENI_DETERIORABILI){
					return true;
				}
				Iterator it = ((DocumentoVenRigaPrm)docVenRiga).getRigheSecondarie().iterator();
				while (it.hasNext())
				{
					DocumentoVenditaRiga riga =(DocumentoVenditaRiga) it.next();
					if(riga.getArticolo().getTipoBene()==Articolo.BENI_DETERIORABILI){
						return true;
					}
				}
			}
          }
		}
	 return false;
	}
	//Fix 21144 fine
   /**
    * Imposto i dati relativi alle righe primarie.
    * @param rigaPrimaria DocumentoVenditaRiga
    * @param docVenTes DocumentoVendita
    * @param numTestata int
    * @throws SQLException
    */
   //private void riempiReportDdtBollaRigaPrimaria(DocumentoVenditaRiga rigaPrimaria, DocumentoVendita docVenTes, int numTestata) throws SQLException { //Fix 4871
   protected void riempiReportDdtBollaRigaPrimaria(DocumentoVenditaRiga rigaPrimaria, DocumentoVendita docVenTes, int numTestata) throws SQLException { //4871
	   //Fix 44475 inizio
	   /*
//    MG FIX 3581
      CausaleRigaDocVen causaleRiga = rigaPrimaria.getCausaleRiga();
      if (causaleRiga != null && causaleRiga.getTipoRiga() == TipoRiga.MERCE &&
            causaleRiga.isRigaMerceAValore())
         return;
//    MG FIX 3581
	    */
	   if(isRigaMerceAValore(rigaPrimaria))
		   return;
	   //Fix 44475 fine

      riempiReportDdtBollaRiga(rigaPrimaria, docVenTes, numTestata, true);
//    MG FIX 3497
      //compila eventuali righe lotto
      isRigaLottoPrm = true;//Fix 24719
      if (rigaPrimaria.getArticolo().isArticLotto() && rigaPrimaria.getRigheLotto() != null)
         riempiReportDdtBollaRigheLotto(rigaPrimaria);
//    MG FIX 3497
      //List righeSecondarie = ((DocumentoVenRigaPrm)rigaPrimaria).getRigheSecondarie();//Fix 4871
      //riempiReportDdtBollaRigaSecondaria(righeSecondarie, docVenTes, numTestata); //Fix 4871
      riempiReportDdtBollaRigaSecondaria((DocumentoVenRigaPrm)rigaPrimaria, docVenTes, numTestata);//Fix 4871
   }

   /**
    * imposto i dati relativi alle righe secondarie
    * @param righeSecondarie List
    * @param docVenTes DocumentoVendita
    * @param numTestata int
    * @throws SQLException
    */
   //private void riempiReportDdtBollaRigaSecondaria(List righeSecondarie, DocumentoVendita docVenTes, int numTestata) throws SQLException { //Fix 4871
   protected  void riempiReportDdtBollaRigaSecondaria(DocumentoVenRigaPrm rigaPrm , DocumentoVendita docVenTes, int numTestata) throws SQLException { //Fix 4871
      Iterator iterator = rigaPrm.getRigheSecondarie().iterator();
      while (iterator.hasNext()) {
//       MG FIX 3497
         DocumentoVenditaRiga rigaDoc = (DocumentoVenditaRiga) iterator.next();
//MG FIX 12046 inizio
                        if (rigaDoc.getDatiComuniEstesi().getStato() != DatiComuniEstesi.ANNULLATO) {
//MG FIX 12046 fine
                          riempiReportDdtBollaRiga(rigaDoc,docVenTes, numTestata, false);
                          // eventuali righe lotto
                          if (rigaDoc.getArticolo().isArticLotto() && rigaDoc.getRigheLotto() != null) {
                            isRigaLottoPrm = false;//Fix 24719
                            riempiReportDdtBollaRigheLotto(rigaDoc);
                          }
         }
//       MG FIX 3497

      }
   }


// MG FIX 3497
   //private void riempiReportDdtBollaRigheLotto(DocumentoVenditaRiga rigaDoc) throws SQLException { //Fix 4871
   protected void riempiReportDdtBollaRigheLotto(DocumentoVenditaRiga rigaDoc) throws SQLException { //Fix 4871
      Iterator iterator = rigaDoc.getRigheLotto().iterator();
      while (iterator.hasNext()) {
         //Fix 6177 - inizio (introdotta variabile rigaLotto)
         DocumentoVenRigaLotto rigaLotto = (DocumentoVenRigaLotto)iterator.next();
         ReportDdtBollaRiga rigaBolla = riempiReportDdtBollaRigaLotto(rigaLotto, rigaDoc);
         //Fix 6177 - fine
         if (rigaBolla != null) {
            rigaBolla.setDetRigaJob(++iContatoreRighe);
            try {
               int rcr = rigaBolla.save();
               //Fix 6177 - inizio
               if (rcr >= 0) {
                 riempiDDTRigaLotto(rigaBolla);//Fix 24719
                  if (rigaLotto.getArticolo().isArticoloMatric()) {
                     PersDatiMagazzino pdm = PersDatiMagazzino.getCurrentPersDatiMagazzino();
                     char esposizMatr = pdm.getMatricEsposizioneDDT();
                     if (esposizMatr != PersDatiMagazzino.MATR_ESP_STAMPE_NO) {
                        riempiReportDdtBollaRigaMatricole(rigaLotto, rigaDoc, esposizMatr);
                     }
                  }
               }
               //Fix 6177 - fine
            }
            catch(Exception e) {
               e.printStackTrace(Trace.excStream);
            }
         }
      }
   }

   //private ReportDdtBollaRiga riempiReportDdtBollaRigaLotto(DocumentoVenRigaLotto rigaLotto, DocumentoVenditaRiga docVenRiga) throws SQLException { //Fix 4871
   protected ReportDdtBollaRiga riempiReportDdtBollaRigaLotto(DocumentoVenRigaLotto rigaLotto, DocumentoVenditaRiga docVenRiga) throws SQLException {//Fix 4871
      //...Creo un oggetto di tipo ReportDdtBollaRiga
      ReportDdtBollaRiga rigaBolla = (ReportDdtBollaRiga)Factory.createObject(ReportDdtBollaRiga.class.getName());

      //...Pagina 1
      rigaBolla.setBatchJobId(testataBolla.getBatchJobId());
      rigaBolla.setReportNr(testataBolla.getReportNr());
      rigaBolla.setRigaJobId(testataBolla.getRigaJobId());
      rigaBolla.setTipoRigaReport(ReportDdtBollaRiga.TIPO_RIGA_LOTTO);

      rigaBolla.setStatoAvanzamento(rigaLotto.getStatoAvanzamento());
      rigaBolla.setRAzienda(rigaLotto.getIdAzienda());
      rigaBolla.setIdAnnoDoc(rigaLotto.getAnnoDocumento());
      rigaBolla.setIdNumeroDoc(rigaLotto.getNumeroDocumento());
      rigaBolla.setIdRigaDoc(rigaLotto.getNumeroRigaDocumento());
      rigaBolla.setIdDetRigaDoc(rigaLotto.getDettaglioRigaDocumento());
      //Fix 24719 inizio
      if (docVenRiga.getTestata().getDataDocumento() != null)
        rigaBolla.setDataDoc(docVenRiga.getTestata().getDataDocumento());
      //Fix 24719 fine
      rigaBolla.setRArticolo(rigaLotto.getIdArticolo());//Fix11173
      //inizio 11307
      if (rigaLotto.getLotto() != null) {
        rigaBolla.setDataScdLotto(rigaLotto.getLotto().getDataScadenza());
      }
        //fine 11307
      rigaBolla.setStatoSaldo(docVenRiga.isRigaSaldata());
      rigaBolla.setSplRiga(docVenRiga.getSpecializzazioneRiga());

      rigaBolla.setIdArtClifor(docVenRiga.getIdArticolo());
      if (docVenRiga.getArticolo() != null){
         String des1 = docVenRiga.getArticolo().getDescrizioneArticoloNLS().getDescrizione();
         String des2 = docVenRiga.getDescrizioneArticolo();
         if (des1 != null && des2 != null && des1.equals(des2))
            rigaBolla.setDesArticolo(getDescrizioneInLinguaCorrente(docVenRiga.getArticolo().getDescrizioneArticoloNLS()));
         else
            rigaBolla.setDesArticolo(des2);
      }


      rigaBolla.setIdLotto(rigaLotto.getIdLotto());

      rigaBolla.setSpesaPrc(false);
      rigaBolla.setNumDecUnitari(new BigDecimal(0));

      rigaBolla.setQtaUm(rigaLotto.getServizioQta().getQuantitaInUMRif());
      rigaBolla.setQtaUmPrm(rigaLotto.getServizioQta().getQuantitaInUMPrm());
      rigaBolla.setQtaUmSec(rigaLotto.getServizioQta().getQuantitaInUMSec());

      rigaBolla.setPriorita(docVenRiga.getPriorita());
      rigaBolla.setStato(docVenRiga.getDatiComuniEstesi().getStato());
      rigaBolla.setRUtenteCrz(docVenRiga.getDatiComuniEstesi().getIdUtenteCrz());
      rigaBolla.setRUtenteAgg(docVenRiga.getDatiComuniEstesi().getIdUtenteAgg());
      rigaBolla.setTimestamp(docVenRiga.getDatiComuniEstesi().getTimestamp());
      rigaBolla.setTimestampAgg(docVenRiga.getDatiComuniEstesi().getTimestampAgg());

      return rigaBolla;
   }

// MG FIX 3497


   /**
    * riempiReportDdtBollaRiga.
    * @param docVenRiga DocumentoVenditaRiga
    * @param docVenTes DocumentoVendita
    * @param numTestata int
    * @param isPrimaria boolean
    * @throws SQLException
    */
   public void riempiReportDdtBollaRiga(DocumentoVenditaRiga docVenRiga, DocumentoVendita docVenTes, int numTestata, boolean isPrimaria) {
      //...Creo un oggetto di tipo ReportDdtBollaRiga
      ReportDdtBollaRiga rigaBolla = (ReportDdtBollaRiga)Factory.createObject(ReportDdtBollaRiga.class.getName());

      //...Pagina 1
      rigaBolla.setBatchJobId(testataBolla.getBatchJobId());
      //rigaBolla.setReportNr(1);//Fix 14762
      rigaBolla.setReportNr(reportNr);//Fix 14762
      rigaBolla.setRigaJobId(numTestata);
      rigaBolla.setDetRigaJob(++iContatoreRighe);
      rigaBolla.setTipoRigaReport(docVenRiga.getTipoRiga());
      rigaBolla.setStatoAvanzamento(docVenRiga.getStatoAvanzamento());
      rigaBolla.setRAzienda(docVenRiga.getIdAzienda());
      rigaBolla.setStatoSaldo(docVenRiga.isRigaSaldata());
      rigaBolla.setIdAnnoDoc(docVenRiga.getAnnoDocumento());
      rigaBolla.setIdNumeroDoc(docVenRiga.getNumeroDocumento());
      rigaBolla.setIdRigaDoc(docVenRiga.getNumeroRigaDocumento());
      rigaBolla.setIdDetRigaDoc(docVenRiga.getDettaglioRigaDocumento());
      //Fix 24719 inizio
      if(docVenRiga.getTestata().getDataDocumento() != null)
        rigaBolla.setDataDoc(docVenRiga.getTestata().getDataDocumento());
      //Fix 24719 fine
      rigaBolla.setSplRiga(docVenRiga.getSpecializzazioneRiga());
      rigaBolla.setRRigaClg(docVenRiga.getIdRigaCollegata());
      rigaBolla.setRDetRigaClg(docVenRiga.getIdDettaglioRigaCollegata());
      rigaBolla.setRAnnoOrd(docVenRiga.getRAnnoOrd());
      rigaBolla.setRNumeroOrd(docVenRiga.getRNumeroOrd());
      rigaBolla.setRRigaOrd(docVenRiga.getRRigaOrd());
      rigaBolla.setRDetRigaOrd(docVenRiga.getRDetRigaOrd());
//    MG FIX 2831
      if (ordVenTes != null) {
         rigaBolla.setDataOrdClifor(ordVenTes.getDataOrdineIntestatario());
         rigaBolla.setNumOrdClifor(ordVenTes.getNumeroOrdineIntestatario());
      }
//    MG FIX 2831


//    --- ATTENZIONE: Questi campi devono essere valorizzati per gli acquisti ---//
//    rigaBolla.setRAnnoOrdp(docVenRiga.getRAnnoOrd());
//    rigaBolla.setRNumeroOrdp(docVenRiga.getRNumeroOrd());
//    rigaBolla.setRRigaOrdp(docVenRiga.getRRigaOrd());
      rigaBolla.setRDetRigaOrdp(new Integer(0));

      if(docVenRiga.getCausaleRiga() != null) {
         rigaBolla.setRCauRigDoc(docVenRiga.getIdCauRig());
         rigaBolla.setDesCauRigDoc(getDescrizioneInLinguaCorrente(docVenRiga.getCausaleRiga().getDescrizione()));
      }
      rigaBolla.setTipoRiga(docVenRiga.getTipoRiga());

//    --- ATTENZIONE: Questi campi devono essere valorizzati per gli acquisti ---//
//    rigaBolla.setLavEsn(false);
//    rigaBolla.setTipoLavEsn(null);

      rigaBolla.setRMagazzino(docVenRiga.getIdMagazzino());
      rigaBolla.setRArticolo(docVenRiga.getIdArticolo());
      rigaBolla.setRVersioneSal(docVenRiga.getIdVersioneSal());

      if(docVenRiga.getConfigurazione() != null) {
         rigaBolla.setRConfigurazione(docVenRiga.getIdConfigurazione());
         rigaBolla.setDesConfigurazione(getDescrizioneInLinguaCorrente(docVenRiga.getConfigurazione().getDescrizione()));
         rigaBolla.setCodConfig(docVenRiga.getConfigurazione().getIdEsternoConfig()); //...FIX 1935
//MG FIX 11553 inizio
                        rigaBolla.setSintesiCfg(getSintesiConfigurazione(docVenRiga.getConfigurazione(), isPrimaria));
//MG FIX 11553 fine
         //Fix 44022 -- Inizio
         rigaBolla.setURLImmaginePicCfg(docVenRiga.getConfigurazione().getURLImmaginePic());
         rigaBolla.setURLImmagineMedCfg(docVenRiga.getConfigurazione().getURLImmagineMed());
         rigaBolla.setURLImmagineGraCfg(docVenRiga.getConfigurazione().getURLImmagineGra());
         //Fix 44022 -- Fine

      }

      rigaBolla.setROperazione(docVenRiga.getROperazione());

//    ...Pagina 2
      rigaBolla.setRVersioneRcs(docVenRiga.getIdVersioneRcs());
      if(!docVenRiga.getRigheLotto().isEmpty())
         rigaBolla.setIdLotto(((DocumentoVenRigaLotto)docVenRiga.getRigheLotto().get(0)).getIdLotto());
      Articolo articolo = docVenRiga.getArticolo();
      if(articolo != null){

//       MG FIX 4315
         // Fix 3044
         // Federico Crosa fix 3145: modificata riga sottostante!
         // prima si recupera l' eventuale descrizione estesa cliente/articolo
         ArticoloCliente articoloCliente = (ArticoloCliente)docVenRiga.recuperaArticoloIntestatario();
         if (articoloCliente != null){
            String idArtCli = articoloCliente.getArticoloPerCliente();
            rigaBolla.setIdArtClifor(idArtCli);
            DescrizioneEstesa desEstesa = articoloCliente.getDescrizioneEst();
            //...FIX 6805 inizio
            //...Il campo DescrizioneArtClifor va riempito SOLO con la descrizione reperita
            //...da ArticolCliente. Se su ArticolCliente la descrizione è null, devo salvare null!
            if (desEstesa.getDescrizione() != null) {
               rigaBolla.setDescrizioneArtClifor(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(((DescrizioneInLingua)desEstesa), lingua));
            	
            }
            //...FIX 6805 fine
         }

//       MG FIX 9846 inizio
         String descrizioneArticoloEstesa = getDesExtArt(articoloCliente, articolo);
         /*
      // in seconda battuta si recupera la descrizione estesa in lingua dell'articolo
      if (descrizioneArticoloEstesa == null)
        descrizioneArticoloEstesa = ImportiDocumentoOrdineUtil.getDescrizioneInLingua((DescrizioneEstesa)articolo.getDescrizioneArticoloNLS(), lingua);
      // infine la descrizione semplice in lingua dell'articolo
      if (descrizioneArticoloEstesa == null)
        descrizioneArticoloEstesa = ImportiDocumentoOrdineUtil.getDescrizioneInLingua((DescrizioneInLingua)articolo.getDescrizioneArticoloNLS(), lingua);
      if (descrizioneArticoloEstesa != null)
          */
//       MG FIX 9846 fine
		 //Fix14727 Inizio RA
         //rigaBolla.setDesArtClifor(descrizioneArticoloEstesa);
         String descInitRiga = (articoloCliente != null && articoloCliente.getDescrizioneEst() != null && !isEm(articoloCliente.getDescrizioneEst().getDescrizioneEstesa())) ? articoloCliente.getDescrizioneEst().getDescrizioneEstesa() : articolo.getDescrizioneArticoloNLS().getDescrizioneEstesa();
         boolean recuparaDescExtDaArt = getRecuparaDescExtDaArt();//34589
         if (PersDatiVen.getCurrentPersDatiVen().getGestioneDescExtArticolo() == PersDatiVen.NON_GESTITA)
           rigaBolla.setDesArtClifor(descrizioneArticoloEstesa);
         else if(!getStampaInLingua())
         {
           //if (!isEm(docVenRiga.getDescrizioneExtArticolo()))//34589
          if (!isEm(docVenRiga.getDescrizioneExtArticolo())|| !recuparaDescExtDaArt)//34589
             rigaBolla.setDesArtClifor(docVenRiga.getDescrizioneExtArticolo());
           else
             rigaBolla.setDesArtClifor(descInitRiga);
         }
         else // if (isEm(docVenRiga.getDescrizioneExtArticolo()) || docVenRiga.getDescrizioneExtArticolo().equals(descInitRiga))//34589
        	 if ((isEm(docVenRiga.getDescrizioneExtArticolo()) && recuparaDescExtDaArt)  ||(docVenRiga.getDescrizioneExtArticolo()!=null && docVenRiga.getDescrizioneExtArticolo().equals(descInitRiga)))//34589
        	 //Fix 19744 inizio
        	 //rigaBolla.setDesArtClifor(descrizioneArticoloEstesa);
        	 rigaBolla.setDesArtClifor(ImportiDocumentoOrdineUtil.getDesExtSoloInLingua(articoloCliente!=null ? articoloCliente.getDescrizioneEst() : null, articolo.getDescrizioneArticoloNLS(), (lingua == null ? linguaDefault : lingua), false));
         	 //Fix 19744 fine
         else
           rigaBolla.setDesArtClifor(docVenRiga.getDescrizioneExtArticolo());

         //Fix14727 Fine RA
//       MG FIX 4315
         // Fix 3044

         //...FIX01237-DZ
         String des1 = docVenRiga.getArticolo().getDescrizioneArticoloNLS().getDescrizione();
         String des2 = docVenRiga.getDescrizioneArticolo();
         if (des1 != null && des2 != null && des1.equals(des2))
            rigaBolla.setDesArticolo(getDescrizioneInLinguaCorrente(docVenRiga.getArticolo().getDescrizioneArticoloNLS()));
         else
            rigaBolla.setDesArticolo(des2);
         //...fine FIX01237-DZ
      }

//    ...FIX02464 - DZ
      if (docVenRiga.getDettaglioRigaDocumento().equals(new Integer(0))){
         CatalEsternoRicerca catalEsn = ((DocumentoVenRigaPrm)docVenRiga).getCatalogoEsterno();
         if (catalEsn != null){
            rigaBolla.setArticoloForCatalEsn(catalEsn.getIdArticoloFor());
            rigaBolla.setFornitoreCatalEsn(catalEsn.getRFornitore());
         }
      }
//    ...fine FIX02464 - DZ

      rigaBolla.setNota(docVenRiga.getNota());

//    MG FIX 3188
      /*
    if(docVenRiga.getCommentHandler() != null){
      rigaBolla.setRGesCommenti(docVenRiga.getCommentHandler().getId());
      String commenti = "";
      try {
        commenti = CommentService.getTrasformerCommentUses(docVenRiga.getCommentHandler(), entity, task, "\n");
      } catch(Exception e) {e.printStackTrace();}
      rigaBolla.setCommenti(commenti);
       */
      try {
         rigaBolla.caricaCommenti(docVenRiga, entity, task, lingua);
      } catch(Exception e) {
         e.printStackTrace();
      }
//    MG FIX 3188

      rigaBolla.setRSpesa(docVenRiga.getIdSpesa());
      rigaBolla.setImpPrcSpesa(docVenRiga.getImportoPercentualeSpesa());
      rigaBolla.setSpesaPrc(docVenRiga.isSpesaPercentuale());

//    ...Imposto UM e quantità di riferimento
      if(docVenRiga.getUMRif() != null){
         rigaBolla.setRUm(docVenRiga.getIdUMRif());
         rigaBolla.setUmFsc(docVenRiga.getUMRif().getUnitaMisuraFsc());
      }
      rigaBolla.setQtaUm(docVenRiga.getServizioQta().getQuantitaInUMRif());
      rigaBolla.setQtaLetUm(ImportiDocumentoOrdineUtil.trasformaQuantitaInLettere(docVenRiga.getServizioQta().getQuantitaInUMRif()));

//    ...Imposto UM e quantità primarie se != null e != da quelle di riferimento
      if (docVenRiga.getUMPrm() != null) {
//       if (!docVenRiga.getIdUMRif().equals(docVenRiga.getIdUMPrm())) { //...FIX 1935
         rigaBolla.setRUmPrm(docVenRiga.getIdUMPrm());
         rigaBolla.setUmFscPrm(docVenRiga.getUMPrm().getUnitaMisuraFsc());
         rigaBolla.setQtaUmPrm(docVenRiga.getServizioQta().getQuantitaInUMPrm());
         rigaBolla.setQtaLetUmPrm(ImportiDocumentoOrdineUtil.trasformaQuantitaInLettere(docVenRiga.getServizioQta().getQuantitaInUMPrm()));
//       }
      }

//    ...Imposto UM e quantità secondarie se != null
      if(docVenRiga.getUMSec() != null) {
         rigaBolla.setRUmSec(docVenRiga.getIdUMSec());
         rigaBolla.setUmFscSec(docVenRiga.getUMSec().getUnitaMisuraFsc());
         rigaBolla.setQtaUmSec(docVenRiga.getServizioQta().getQuantitaInUMSec());
         rigaBolla.setQtaLetUmSec(ImportiDocumentoOrdineUtil.trasformaQuantitaInLettere(docVenRiga.getServizioQta().getQuantitaInUMSec()));
      }

      rigaBolla.setCoeffImpiegoCmp(docVenRiga.getCoefficienteImpiego());
      rigaBolla.setBloQtaCmp(docVenRiga.isBloccoRicalcoloQtaComp());
      rigaBolla.setDataConsegRcs(docVenRiga.getDataConsegnaRichiesta());
      rigaBolla.setDataConsegCfm(docVenRiga.getDataConsegnaConfermata());
      if(docVenRiga.getListinoPrezzi() != null) {
         rigaBolla.setRListino(docVenRiga.getIdListino());
         rigaBolla.setDesListino(getDescrizioneInLinguaCorrente(docVenRiga.getListinoPrezzi().getDescrizione()));
      }

//    ...FIX01240-DZ
      BigDecimal prezzo = docVenRiga.getPrezzo();
      BigDecimal prezzoExtra = docVenRiga.getPrezzoExtra();
      if (PersDatiVen.getCurrentPersDatiVen().isGestionePrezzoExtra()){
         if (prezzoExtra != null && prezzo != null)
            prezzo = prezzo.add(prezzoExtra);
      }
//    ...fine FIX01240-DZ

      rigaBolla.setPrezzo(prezzo);
      rigaBolla.setPrezzoExtra(prezzoExtra);

      if(docVenTes.getValuta() != null) {
         rigaBolla.setNumDecUnitari(docVenTes.getValuta().getNumDecUnitari());
      }
      rigaBolla.setUmPrezzo(docVenRiga.getRiferimentoUMPrezzo());
      rigaBolla.setTpPrezzo(docVenRiga.getTipoPrezzo());

      if(docVenRiga.getAssoggettamentoIVA() != null) {
         rigaBolla.setRAssogIva(docVenRiga.getIdAssogIVA());
         rigaBolla.setAliqivaStr(ImportiDocumentoOrdineUtil.formattaAliquotaIva(docVenRiga.getAssoggettamentoIVA()));
      }

      if(docVenRiga.getResponsabileVendite() != null) {
         rigaBolla.setRResponVenacq(docVenRiga.getIdResponVendite());
         rigaBolla.setDesResponVenacq(getDescrizioneInLinguaCorrente(docVenRiga.getResponsabileVendite().getDescrizione()));
      }

      rigaBolla.setScontoArt1(docVenRiga.getScontoArticolo1());
      rigaBolla.setScontoArt2(docVenRiga.getScontoArticolo2());
      rigaBolla.setMaggiorazione(docVenRiga.getMaggiorazione());

      if(docVenRiga.getSconto() != null) {
         rigaBolla.setRSconto(docVenRiga.getIdSconto());
         rigaBolla.setDesSconto(getDescrizioneInLinguaCorrente(docVenRiga.getSconto().getDescrizione()));
      }

      rigaBolla.setScontoClifor(docVenRiga.getPrcScontoIntestatario());

//    ...Pagina 3
      rigaBolla.setScontoMod(docVenRiga.getPrcScontoModalita());

      if(docVenRiga.getScontoModalita() != null) {
         rigaBolla.setRScontoMod(docVenRiga.getIdScontoMod());
         rigaBolla.setDesScontoMod(getDescrizioneInLinguaCorrente(docVenRiga.getScontoModalita().getDescrizione()));
      }

//    ...FIX 2030 inizio
      //Fix 15651 inizio
      /*String sconti = "";
      if(docVenRiga.getScontoArticolo1() != null && docVenRiga.getScontoArticolo1().compareTo(new BigDecimal("0")) != 0)
         sconti += " " + docVenRiga.getScontoArticolo1();
      if(docVenRiga.getScontoArticolo2() != null && docVenRiga.getScontoArticolo2().compareTo(new BigDecimal("0")) != 0)
         sconti += " " + docVenRiga.getScontoArticolo2();
      rigaBolla.setScontiStr(sconti);*/
      ImportiRigaDocumentoVendita irdv = (ImportiRigaDocumentoVendita) Factory.createObject(ImportiRigaDocumentoVendita.class);
      if (docVenRiga.getTipoPrezzo() == TipoPrezzo.LORDO) {
        Vector sconti = irdv.compilaElencoSconti(docVenRiga);
        rigaBolla.setScontiStr(ImportiDocumentoOrdineUtil.formattaElencoSconti(sconti));
      }
      //Fix 15651 fine
      rigaBolla.setImportoRiga(docVenRiga.getValoreRiga());
//    ...FIX 2030 fine

      if(docVenRiga.getAgente() != null) {
         rigaBolla.setRAgente(docVenRiga.getIdAgente());
         rigaBolla.setDesAgente(docVenRiga.getAgente().getDescription());
         rigaBolla.setPvg1Agente(docVenRiga.getProvvigione1Agente());
         rigaBolla.setPvg2Agente(docVenRiga.getProvvigione2Agente());
      }

      if(docVenRiga.getSubagente() != null) {
         rigaBolla.setRAgenteSub(docVenRiga.getIdAgenteSub());
         rigaBolla.setDesAgenteSub(docVenRiga.getSubagente().getDescription());
         rigaBolla.setPvg1SubAgente(docVenRiga.getProvvigione1Subagente());
         rigaBolla.setPvg2SubAgente(docVenRiga.getProvvigione2Subagente());
      }

      if(docVenRiga.getCommessa() != null) {
         rigaBolla.setRCommessa(docVenRiga.getIdCommessa());
         rigaBolla.setDesCommessa(getDescrizioneInLinguaCorrente(docVenRiga.getCommessa().getDescrizione()));
      }

      if(docVenRiga.getCentroCosto() != null) {
         rigaBolla.setRCentroCosto(docVenRiga.getIdCentroCosto());
         rigaBolla.setDesCentroCosto(getDescrizioneInLinguaCorrente(docVenRiga.getCentroCosto().getDescrizione()));
      }

      if(docVenRiga.getFornitore() != null) {
         rigaBolla.setRFornitore(docVenRiga.getIdFornitore());
         rigaBolla.setDesFornitore(docVenRiga.getFornitore().getRagioneSociale());
      }

      rigaBolla.setPriorita(docVenRiga.getPriorita());
      rigaBolla.setFlagRisUte1(docVenRiga.getFlagRiservatoUtente1());
      rigaBolla.setFlagRisUte2(docVenRiga.getFlagRiservatoUtente2());
      rigaBolla.setFlagRisUte3(docVenRiga.getFlagRiservatoUtente3());
      rigaBolla.setFlagRisUte4(docVenRiga.getFlagRiservatoUtente4());
      rigaBolla.setFlagRisUte5(docVenRiga.getFlagRiservatoUtente5());
      rigaBolla.setStringaRisUte1(docVenRiga.getAlfanumRiservatoUtente1());
      rigaBolla.setStringaRisUte2(docVenRiga.getAlfanumRiservatoUtente2());
      rigaBolla.setNumRisUte1(docVenRiga.getNumeroRiservatoUtente1());
      rigaBolla.setNumRisUte2(docVenRiga.getNumeroRiservatoUtente2());
      rigaBolla.setStato(docVenRiga.getDatiComuniEstesi().getStato());
      rigaBolla.setRUtenteCrz(docVenRiga.getDatiComuniEstesi().getIdUtenteCrz());
      rigaBolla.setRUtenteAgg(docVenRiga.getDatiComuniEstesi().getIdUtenteAgg());
      rigaBolla.setTimestamp(docVenRiga.getDatiComuniEstesi().getTimestamp());
      rigaBolla.setTimestampAgg(docVenRiga.getDatiComuniEstesi().getTimestampAgg());

//    MG FIX 03519 ini
      rigaBolla = persRiempiReportDdtBollaRiga(docVenRiga, docVenTes, rigaBolla);
//    MG FIX 03519 fin

//    MG FIX 7022 inizio
      if (docVenRiga.getTipoRiga() == TipoRigaDocumentoVendita.SERVIZIO_NOLEGGIO ||
            docVenRiga.getTipoRiga() == TipoRigaDocumentoVendita.SERVIZIO_ASSIST_MANUT ||
            docVenRiga.getTipoRiga() == TipoRigaDocumentoVendita.SERVIZIO_CANONE) { // Fix 7663
         AnagraficaBeni bene = docVenRiga.getBene();
         if (bene != null) {
            //MG FIX 7411 inizio
            boolean ok = true;
            if (!isPrimaria) {
               DocumentoVenRigaPrm rigaPrm = ((DocumentoVenRigaSec)docVenRiga).getRigaPrimaria();
               if (rigaPrm.getIdBene() != null && rigaPrm.getIdBene().equals(docVenRiga.getIdBene()))
                  ok = false;
            }
            if (ok) {
               //MG FIX 7411 fine
               rigaBolla.setIdBene(docVenRiga.getIdBene());
               rigaBolla.setDescrBene(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(((DescrizioneInLingua)bene.getDescrizione()), lingua));
               rigaBolla.setMarcaBene(bene.getDIMarca());
               rigaBolla.setModelloBene(bene.getDIModello());
               rigaBolla.setTelaioBene(bene.getDITelaio());
               rigaBolla.setTargaBene(bene.getDITarga());
               rigaBolla.setCostruttoreBene(bene.getDSCostruttore());
               rigaBolla.setAnnoFabbrBene(bene.getDSAnnoFabbric()!=null ? bene.getDSAnnoFabbric().toString() : null);
            }
         }
         if (docVenRiga.getNumeroOrdineServizio() != null) {
            rigaBolla.setAttivazContratto(docVenRiga.isConfFineAttivContratto());
            rigaBolla.setAnnoOrdineServizio(docVenRiga.getAnnoOrdineServizio());
            rigaBolla.setNumeroOrdineServizio(docVenRiga.getNumeroOrdineServizio());
         }
      }
//    MG FIX 7022 fine
//    Inizio 7680
      rigaBolla.setDataInizioAttivContratto(docVenRiga.getDataInizioAttivContratto());
      rigaBolla.setDataFineAttivContratto(docVenRiga.getDataFineAttivContratto());
      rigaBolla.setOraInizioAttivContratto(docVenRiga.getOraInizioAttivContratto());
      rigaBolla.setOraFineAttivContratto(docVenRiga.getOraFineAttivContratto());
//    Fine 7680
//    Inizio 7559
      rigaBolla.setRifCommessaCli(docVenRiga.getRifCommessaCli());
      rigaBolla.setNumBollaTrasf(docVenRiga.getNumBollaTrasf());
      rigaBolla.setDataBollaTrasf(docVenRiga.getDataBollaTrasf());
//    Fine 7559


		//Fix 41027 inizio
      	rigaBolla.setStringaEDI1(docVenRiga.getStringaEDI1());
      	rigaBolla.setStringaEDI2(docVenRiga.getStringaEDI2());
      	rigaBolla.setDecimaleEDI1(docVenRiga.getDecimaleEDI1());
      	rigaBolla.setDecimaleEDI2(docVenRiga.getDecimaleEDI2());
		//Fix 41027 fine

      gestioneOriginePreferenziale(docVenRiga, rigaBolla);//Fix 33992
      caricaAltriDatiRiga(docVenRiga, rigaBolla);//Fix 34036
      try {
         int rcr = rigaBolla.save();
         //Fix 24719 inizio
         if(rcr>0)
           riempiDDTRiga(rigaBolla,docVenRiga,isPrimaria);
         //Fix 24719 fine
      }
      catch(Exception e) {
        e.printStackTrace(Trace.excStream);
      }
      
   }

   /**
    * Riempie i campi del destinario cercando sull'ordine se sia settata una SequenzaIndirizzo,
    * un destinatario di vendita o se i dati siano stati inseriti manualmente dell'utente
    * @param docVenTes DocumentoVendita
    * @param testataBolla ReportDdtBollaTestata
    */
   private void fillClienteDestinatario(DocumentoVendita docVenTes, ReportDdtBollaTestata testataBolla) {
//    MG FIX 2415
      // GESTIONE CLIENTE DESTINATARIO SE STAMPA MULTIPLA
      if (!isStampaSingola) {
         String idClienteDest = docVenTes.getIdDenAbt();

         // è stato indicato un cliente come destinazione
         if (idClienteDest != null && !idClienteDest.equals("")) {
            testataBolla.setRSequenzaInd(null);
            testataBolla.setRDenAbt(docVenTes.getIdDenAbt());
            ClienteVendita destinatario = docVenTes.getClienteDestinatario();
//          MG FIX 3885
            //testataBolla.fillDatiAnagraficiDestinatario(destinatario.getDatiAnagraficiValidiAl(docVenTes.getDataDocumento()), lingua);//Fix 34155
            testataBolla.fillDatiAnagraficiDestinatario(destinatario.getDatiAnagraficiValidiAl(testataBolla.getDataDoc()), lingua);//Fix 34155
//          MG FIX 3885
         }

         else {
            BigDecimal idSequenzaInd = docVenTes.getIdSequenzaInd();
            if (idSequenzaInd != null) {
               // è stato indicato un numero indirizzo come destinazione
               testataBolla.setRSequenzaInd(docVenTes.getIdSequenzaInd());
               testataBolla.setRDenAbt(null);
               IndirizzoPrimRose indirizzo = docVenTes.getIndirizzo().getDatiIndirizzo();
               if(indirizzo != null) {
                  testataBolla.setRagioneSocDen(docVenTes.getIndirizzo().getRagioneSocialeCompleta()); //MG FIX 4809
                  //testataBolla.setIndirizzoDen(indirizzo.getIndirizzo());//23645
                  testataBolla.setIndirizzoDen(getIndirizzoLunga(indirizzo));//23645
                  testataBolla.setLocalitaDen(indirizzo.getLocalita());
                  testataBolla.setCapDen(indirizzo.getCAP());
                  testataBolla.setRNazioneDen(indirizzo.getIdNazione());
                  testataBolla.setRProvinciaDen(indirizzo.getIdProvincia());
                  if (indirizzo.getNazione() != null)
                     testataBolla.setDesNazioneDen(getDescrizioneInLinguaCorrente(indirizzo.getNazione().getDescrizione()));
               }
            }
            else {
               if (docVenTes.getRagioneSocaleDest()!=null && !docVenTes.getRagioneSocaleDest().equals("")){
                  // la destinazione è stata introdotta manualmente
                  testataBolla.setRSequenzaInd(null);
                  testataBolla.setRDenAbt(null);
                  testataBolla.setRagioneSocDen(docVenTes.getRagioneSocaleDest());
                  testataBolla.setIndirizzoDen(docVenTes.getIndirizzoDestinatario());
                  testataBolla.setLocalitaDen(docVenTes.getLocalitaDestinatario());
                  testataBolla.setCapDen(docVenTes.getCAPDestinatario());
                  testataBolla.setRNazioneDen(docVenTes.getIdNazioneDen());
                  testataBolla.setRProvinciaDen(docVenTes.getIdProvinciaDen());
                  if (docVenTes.getNazione() != null)
                     testataBolla.setDesNazioneDen(getDescrizioneInLinguaCorrente(docVenTes.getNazione().getDescrizione()));
               }
               else {
                  // non è stata introdotta alcuna destinazione: uso il cliente intestatario
                  ClienteVendita destinatario = docVenTes.getCliente();
//                MG FIX 3885
                //testataBolla.fillDatiAnagraficiDestinatario(destinatario.getDatiAnagraficiValidiAl(docVenTes.getDataDocumento()), lingua);//Fix 34155
                  testataBolla.fillDatiAnagraficiDestinatario(destinatario.getDatiAnagraficiValidiAl(testataBolla.getDataDoc()), lingua);//Fix 34155
//                MG FIX 3885
               }
            }
         }
         return;
      }
//    MG FIX 2415

      // GESTIONE CLIENTE DESTINATARIO SE STAMPA SINGOLA
      //...FIX 1634 (reperisco i dati del destinatario dalla gui della bolla e non dal documento)
      if (getIdSequenzaInd() != null) {
         testataBolla.setRSequenzaInd(getIdSequenzaInd());
         IndirizzoPrimRose indirizzo = getIndirizzo().getDatiIndirizzo();
         testataBolla.setRDenAbt(null);
         testataBolla.setRagioneSocDen(getIndirizzo().getRagioneSocialeCompleta()); //MG FIX 4809 //...LP 1466
        //testataBolla.setIndirizzoDen(indirizzo.getIndirizzo());//23645
        testataBolla.setIndirizzoDen(getIndirizzoLunga(indirizzo));//23645
         testataBolla.setLocalitaDen(indirizzo.getLocalita());
         testataBolla.setCapDen(indirizzo.getCAP());
         testataBolla.setRNazioneDen(indirizzo.getIdNazione());
//       MG FIX 5416
         if (indirizzo.getNazione() != null)
            testataBolla.setDesNazioneDen(getDescrizioneInLinguaCorrente(indirizzo.getNazione().getDescrizione())); //...LP 01509
         testataBolla.setRProvinciaDen(indirizzo.getIdProvincia());
      }

      else if (getIdDenAbt() != null) {
         testataBolla.setRSequenzaInd(null);
//       MG FIX 2415
//       testataBolla.setRDenAbt(destinatario.getIdDestinatario());
         testataBolla.setRDenAbt(getIdDenAbt());
//       MG FIX 2415

//       MG FIX 3885
         ClienteVendita destinatario = getClienteDestinatario();
         //testataBolla.fillDatiAnagraficiDestinatario(destinatario.getDatiAnagraficiValidiAl(docVenTes.getDataDocumento()), lingua);//Fix 34155
         testataBolla.fillDatiAnagraficiDestinatario(destinatario.getDatiAnagraficiValidiAl(testataBolla.getDataDoc()), lingua);//Fix 34155
//       MG FIX 3885
      }
      else {
         testataBolla.setRSequenzaInd(null);
         testataBolla.setRDenAbt(null);
         //... i dati sono stati inseriti manualmente
         if (getRagioneSocaleDest()!=null && !getRagioneSocaleDest().equals("")){
            testataBolla.setRagioneSocDen(getRagioneSocaleDest());
            testataBolla.setIndirizzoDen(getIndirizzoDestinatario());
            testataBolla.setLocalitaDen(getLocalitaDestinatario());
            testataBolla.setCapDen(getCAPDestinatario());
            testataBolla.setRNazioneDen(getIdNazioneDen());
            if (getNazione() != null) {
               testataBolla.setDesNazioneDen(getDescrizioneInLinguaCorrente(getNazione().getDescrizione()));
            }
            testataBolla.setRProvinciaDen(getIdProvinciaDen());
         }
         //..vengono ripresi quelli del cliente di intestatazione
         else{
//          MG FIX 3885
            //testataBolla.fillDatiAnagraficiDestinatario(docVenTes.getCliente().getDatiAnagraficiValidiAl(docVenTes.getDataDocumento()), lingua);//Fix 34155
        	 testataBolla.fillDatiAnagraficiDestinatario(docVenTes.getCliente().getDatiAnagraficiValidiAl(testataBolla.getDataDoc()), lingua);//Fix 34155
//          MG FIX 3885
         }
      }
      //...FIX 1634 fine
   }

   /**
    * costruisciWhere.
    * @return String
    */
   public String costruisciWhere() {
      String whstr = DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.ID_AZIENDA + " = '" + getIdAzienda() + "' " +
      getcondizioneTipoBolla();//Fix 23545
      //"AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.TIPO_BOLLA + " = '" + TipoBolla.DDT + "' "; 
      // Fix 4654
      whstr += "AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.TP_BLOCCO_LSP + " <> 'I' ";
      // Fine fix 4654
      String whflr = getCondizioniWhere().getCondizioneWhere();

      //Fix 18448 - inizio
      whflr = modificaCondizioniFiltroPers(whflr);
      //Fix 18448 - fine

      if (getAzione() == ReportDdtBollaTestata.PRESTAMPA || getAzione() == ReportDdtBollaTestata.STAMPA)
         whstr += "AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STATO_AVANZAMENTO + " = '" + StatoAvanzamento.DEFINITIVO + "' " +
         "AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STP_BOLLA + " = '" + StatoAttivita.NO + "' " +
         "AND (" + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.COL_MAGAZZINO + " = '" + StatoAttivita.NO + "' OR " +
         // Fix 1359
         DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.COL_MAGAZZINO + " = '" + StatoAttivita.DA_RIESEGUIRE + "')";
      // Fine fix 1359

      else if (getAzione() == ReportDdtBollaTestata.RISTAMPA)
         whstr += "AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STATO_AVANZAMENTO + " = '" + StatoAvanzamento.DEFINITIVO + "' " +
         "AND (" + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STP_BOLLA + " = '" + StatoAttivita.DA_RIESEGUIRE + "' " +
         "OR " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STP_BOLLA + " = '" + StatoAttivita.ESEGUITO + "') " +
         "AND (" + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.COL_MAGAZZINO + " = '" + StatoAttivita.NO + "' " +
         "OR " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.COL_MAGAZZINO + " = '" + StatoAttivita.DA_RIESEGUIRE + "') ";

      else if (getAzione() == ReportDdtBollaTestata.RIS_COL)
         whstr += "AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STATO_AVANZAMENTO + " = '" + StatoAvanzamento.DEFINITIVO + "' " +
         "AND (" + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STP_BOLLA + " = '" + StatoAttivita.DA_RIESEGUIRE + "' " +
         "OR " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STP_BOLLA + " = '" + StatoAttivita.ESEGUITO + "') " +
         "AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.COL_MAGAZZINO + " = '" + StatoAttivita.ESEGUITO + "' ";

      if (whflr != null && !whflr.equals(""))
         whstr += "AND " + whflr;

      return whstr;
   }

   /**
    * getColonneOrderBy.
    * @return Vector
    */
   public Vector getColonneOrderBy() {
      return condizioniOrderBy.getColonneOrderBy();
   }

   /**
    * getCondizioniWhere.
    * @return CondizioniFiltri
    */
   public CondizioniFiltri getCondizioniWhere() {
      return condizioniWhere;
   }

   /**
    * getCondizioniOrderBy.
    * @return CondizioniOrdinamento
    */
   public CondizioniOrdinamento getCondizioniOrderBy() {
      return condizioniOrderBy;
   }

   /**
    * setAzione.
    * @param az char
    */
   public void setAzione(char az) {
      azione = az;
   }

   /**
    * getAzione.
    * @return char
    */
   public char getAzione() {
      return azione;
   }

   /**
    * setDataStampa.
    * @param data java.sql.Date
    */
   public void setDataStampa(java.sql.Date data) {
      dataStampa = data;
   }

   /**
    * getDataStampa.
    * @return java.sql.Date
    */
   public java.sql.Date getDataStampa() {
      return dataStampa;
   }

   /**
    * setDataInizioTrasporto.
    * @param data java.sql.Date
    */
   public void setDataInizioTrasporto(java.sql.Date data) {
      dataInizioTrasporto = data;
   }

   /**
    * getDataInizioTrasporto.
    * @return java.sql.Date
    */
   public java.sql.Date getDataInizioTrasporto() {
      return dataInizioTrasporto;
   }

   /**
    * setOraInizioTrasporto.
    * @param ora java.sql.Time
    */
   public void setOraInizioTrasporto(java.sql.Time ora) {
      oraInizioTrasporto = ora;
   }

   /**
    * getOraInizioTrasporto.
    * @return java.sql.Time
    */
   public java.sql.Time getOraInizioTrasporto() {
      return oraInizioTrasporto;
   }

   /**
    * setStampaInLingua.
    * @param stpInLingua boolean
    */
   public void setStampaInLingua(boolean stpInLingua) {
      stampaInLingua = stpInLingua;
   }

   /**
    * getStampaInLingua.
    * @return boolean
    */
   public boolean getStampaInLingua() {
      return stampaInLingua;
   }

   /**
    * setCausaleTrasporto.
    * @param cauTrasporto CausaleTrasporto
    */
   public void setCausaleTrasporto(CausaleTrasporto cauTrasporto) {
      String idAzienda = null;
      if (causaleTrasporto != null)
         idAzienda= KeyHelper.getTokenObjectKey(causaleTrasporto.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      causaleTrasporto.setObject(cauTrasporto);
   }

   /**
    * getCausaleTrasporto.
    * @return CausaleTrasporto
    */
   public CausaleTrasporto getCausaleTrasporto() {
      return (CausaleTrasporto)causaleTrasporto.getObject();
   }

   /**
    * setCausaleTrasportoKey.
    * @param key String
    */
   public void setCausaleTrasportoKey(String key) {
      causaleTrasporto.setKey(key);
      String idAzienda = null;
      if (causaleTrasporto != null)
         idAzienda= KeyHelper.getTokenObjectKey(causaleTrasporto.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getCausaleTrasportoKey.
    * @return String
    */
   public String getCausaleTrasportoKey() {
      return causaleTrasporto.getKey();
   }

   /**
    * setIdCauTrasporto.
    * @param rCauTrasporto String
    */
   public void setIdCauTrasporto(String rCauTrasporto) {
      String key = causaleTrasporto.getKey();
      causaleTrasporto.setKey(KeyHelper.replaceTokenObjectKey(key , 2, rCauTrasporto));
   }

   /**
    * getIdCauTrasporto.
    * @return String
    */
   public String getIdCauTrasporto() {
      String key = causaleTrasporto.getKey();
      String objRCauTrasporto = KeyHelper.getTokenObjectKey(key,2);
      return objRCauTrasporto;
   }

   /**
    * setModalitaSpedizione.
    * @param modSpedizione ModalitaSpedizione
    */
   public void setModalitaSpedizione(ModalitaSpedizione modSpedizione) {
      String idAzienda = null;
      if (modalitaSpedizione != null)
         idAzienda= KeyHelper.getTokenObjectKey(modalitaSpedizione.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      modalitaSpedizione.setObject(modSpedizione);
   }

   /**
    * getModalitaSpedizione.
    * @return ModalitaSpedizione
    */
   public ModalitaSpedizione getModalitaSpedizione() {
      return (ModalitaSpedizione)modalitaSpedizione.getObject();
   }

   /**
    * setModalitaSpedizioneKey.
    * @param key String
    */
   public void setModalitaSpedizioneKey(String key) {
      modalitaSpedizione.setKey(key);
      String idAzienda = null;
      if (modalitaSpedizione != null)
         idAzienda= KeyHelper.getTokenObjectKey(modalitaSpedizione.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getModalitaSpedizioneKey.
    * @return String
    */
   public String getModalitaSpedizioneKey() {
      return modalitaSpedizione.getKey();
   }

   /**
    * setIdModSpedizione.
    * @param rModSpedizione String
    */
   public void setIdModSpedizione(String rModSpedizione) {
      String key = modalitaSpedizione.getKey();
      modalitaSpedizione.setKey(KeyHelper.replaceTokenObjectKey(key , 2, rModSpedizione));
   }

   /**
    * getIdModSpedizione.
    * @return String
    */
   public String getIdModSpedizione() {
      String key = modalitaSpedizione.getKey();
      String objRModSpedizione = KeyHelper.getTokenObjectKey(key,2);
      return objRModSpedizione;
   }


   /**
    * setIdAziendaInternal.
    * @param idAzienda String
    */
   protected void setIdAziendaInternal(String idAzienda) {
      causaleTrasporto.setKey(KeyHelper.replaceTokenObjectKey(causaleTrasporto.getKey(), 1, idAzienda));
      modalitaConsegna.setKey(KeyHelper.replaceTokenObjectKey(modalitaConsegna.getKey(), 1, idAzienda));
      modalitaSpedizione.setKey(KeyHelper.replaceTokenObjectKey(modalitaSpedizione.getKey(), 1, idAzienda));
      aspettoEsteriore.setKey(KeyHelper.replaceTokenObjectKey(aspettoEsteriore.getKey(), 1, idAzienda));
      vettore1.setKey(KeyHelper.replaceTokenObjectKey(vettore1.getKey(), 1, idAzienda));
      vettore2.setKey(KeyHelper.replaceTokenObjectKey(vettore2.getKey(), 1, idAzienda));
      vettore3.setKey(KeyHelper.replaceTokenObjectKey(vettore3.getKey(), 1, idAzienda));
      //...FIX 1634
      iClienteDestinatario.setKey(KeyHelper.replaceTokenObjectKey(iClienteDestinatario.getKey(), 1, idAzienda));
   }

   /**
    * setModalitaConsegna.
    * @param modConsegna ModalitaConsegna
    */
   public void setModalitaConsegna(ModalitaConsegna modConsegna) {
      String idAzienda = null;
      if (modalitaConsegna != null)
         idAzienda= KeyHelper.getTokenObjectKey(modalitaConsegna.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      modalitaConsegna.setObject(modConsegna);
   }

   /**
    * getModalitaConsegna.
    * @return ModalitaConsegna
    */
   public ModalitaConsegna getModalitaConsegna() {
      return (ModalitaConsegna)modalitaConsegna.getObject();
   }

   /**
    * setModalitaConsegnaKey.
    * @param key String
    */
   public void setModalitaConsegnaKey(String key) {
      modalitaConsegna.setKey(key);
      String idAzienda = null;
      if (modalitaConsegna != null)
         idAzienda= KeyHelper.getTokenObjectKey(modalitaConsegna.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getModalitaConsegnaKey.
    * @return String
    */
   public String getModalitaConsegnaKey() {
      return modalitaConsegna.getKey();
   }

   /**
    * setIdModConsegna.
    * @param rModConsegna String
    */
   public void setIdModConsegna(String rModConsegna) {
      String key = modalitaConsegna.getKey();
      modalitaConsegna.setKey(KeyHelper.replaceTokenObjectKey(key , 2, rModConsegna));
   }

   /**
    * getIdModConsegna.
    * @return String
    */
   public String getIdModConsegna() {
      String key = modalitaConsegna.getKey();
      String objRModConsegna = KeyHelper.getTokenObjectKey(key,2);
      return objRModConsegna;
   }

   /**
    * setVettore1.
    * @param vet1 FornitoreAcquisto
    */
   public void setVettore1(FornitoreAcquisto vet1) {
      String idAzienda = null;
      if (vettore1 != null)
         idAzienda= KeyHelper.getTokenObjectKey(vettore1.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      vettore1.setObject(vet1);
   }

   /**
    * setVettoreKey1.
    * @param key String
    */
   public void setVettore1Key(String key) {
      vettore1.setKey(key);
      String idAzienda = null;
      if (vettore1 != null)
         idAzienda= KeyHelper.getTokenObjectKey(vettore1.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getVettore1Key.
    * @return String
    */
   public String getVettore1Key() {
      return vettore1.getKey();
   }

   /**
    * setIdVettore1.
    * @param vet1 String
    */
   public void setIdVettore1(String vet1) {
      String key = vettore1.getKey();
      vettore1.setKey(KeyHelper.replaceTokenObjectKey(key , 2, vet1));
   }

   /**
    * getIdVettore1.
    * @return String
    */
   public String getIdVettore1() {
      String key = vettore1.getKey();
      return KeyHelper.getTokenObjectKey(key , 2);
   }

   /**
    * getVettore1.
    * @return FornitoreAcquisto
    */
   public FornitoreAcquisto getVettore1() {
      return (FornitoreAcquisto)vettore1.getObject();
   }

   /**
    * setVettore2.
    * @param vet2 FornitoreAcquisto
    */
   public void setVettore2(FornitoreAcquisto vet2) {
      String idAzienda = null;
      if (vettore2 != null)
         idAzienda= KeyHelper.getTokenObjectKey(vettore2.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      vettore2.setObject(vet2);
   }

   /**
    * setVettoreKey2.
    * @param key String
    */
   public void setVettore2Key(String key) {
      vettore2.setKey(key);
      String idAzienda = null;
      if (vettore2 != null)
         idAzienda= KeyHelper.getTokenObjectKey(vettore2.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getVettore2Key.
    * @return String
    */
   public String getVettore2Key() {
      return vettore2.getKey();
   }

   /**
    * setIdVettore2.
    * @param vet2 String
    */
   public void setIdVettore2(String vet2) {
      String key = vettore2.getKey();
      vettore2.setKey(KeyHelper.replaceTokenObjectKey(key , 2, vet2));
   }

   /**
    * getIdVettore2.
    * @return String
    */
   public String getIdVettore2() {
      String key = vettore2.getKey();
      return KeyHelper.getTokenObjectKey(key , 2);
   }

   /**
    * getVettore2.
    * @return FornitoreAcquisto
    */
   public FornitoreAcquisto getVettore2() {
      return (FornitoreAcquisto)vettore2.getObject();
   }

   /**
    * setVettore3.
    * @param vet3 FornitoreAcquisto
    */
   public void setVettore3(FornitoreAcquisto vet3) {
      String idAzienda = null;
      if (vettore3 != null)
         idAzienda= KeyHelper.getTokenObjectKey(vettore3.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      vettore3.setObject(vet3);
   }

   /**
    * setVettoreKey3.
    * @param key String
    */
   public void setVettore3Key(String key) {
      vettore3.setKey(key);
      String idAzienda = null;
      if (vettore3 != null)
         idAzienda= KeyHelper.getTokenObjectKey(vettore3.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getVettore3Key.
    * @return String
    */
   public String getVettore3Key() {
      return vettore3.getKey();
   }

   /**
    * setIdVettore3.
    * @param vet3 String
    */
   public void setIdVettore3(String vet3) {
      String key = vettore3.getKey();
      vettore3.setKey(KeyHelper.replaceTokenObjectKey(key , 2, vet3));
   }

   /**
    * getIdVettore3.
    * @return String
    */
   public String getIdVettore3() {
      String key = vettore3.getKey();
      return KeyHelper.getTokenObjectKey(key , 2);
   }

   /**
    * getVettore3.
    * @return FornitoreAcquisto
    */
   public FornitoreAcquisto getVettore3() {
      return (FornitoreAcquisto)vettore3.getObject();
   }

   /**
    * setAspettoEsteriore.
    * @param aspEsteriore AspettoEsteriore
    */
   public void setAspettoEsteriore(AspettoEsteriore aspEsteriore) {
      String idAzienda = null;
      if (aspettoEsteriore != null)
         idAzienda= KeyHelper.getTokenObjectKey(aspettoEsteriore.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      aspettoEsteriore.setObject(aspEsteriore);
   }

   /**
    * getAspettoEsteriore.
    * @return AspettoEsteriore
    */
   public AspettoEsteriore getAspettoEsteriore() {
      return (AspettoEsteriore)aspettoEsteriore.getObject();
   }

   /**
    * setAspettoEsterioreKey.
    * @param key String
    */
   public void setAspettoEsterioreKey(String key) {
      aspettoEsteriore.setKey(key);
      String idAzienda = null;
      if (aspettoEsteriore != null)
         idAzienda= KeyHelper.getTokenObjectKey(aspettoEsteriore.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getAspettoEsterioreKey.
    * @return String
    */
   public String getAspettoEsterioreKey() {
      return aspettoEsteriore.getKey();
   }

   /**
    * setIdAspettoEsn.
    * @param rAspettoEsn String
    */
   public void setIdAspettoEsn(String rAspettoEsn) {
      String key = aspettoEsteriore.getKey();
      aspettoEsteriore.setKey(KeyHelper.replaceTokenObjectKey(key , 2, rAspettoEsn));
   }

   /**
    * getIdAspettoEsn.
    * @return String
    */
   public String getIdAspettoEsn() {
      String key = aspettoEsteriore.getKey();
      String objRAspettoEsn = KeyHelper.getTokenObjectKey(key,2);
      return objRAspettoEsn;
   }

   /**
    * setNumeroColli.
    * @param numColli int
    */
   public void setNumeroColli(int numColli) {
      numeroColli = numColli;
   }

   /**
    * getNumeroColli.
    * @return int
    */
   public int getNumeroColli() {
      return numeroColli;
   }

   /**
    * setPesoLordo.
    * @param pLordo BigDecimal
    */
   public void setPesoLordo(BigDecimal pLordo) {
      pesoLordo = pLordo;
   }

   /**
    * getPesoLordo.
    * @return BigDecimal
    */
   public BigDecimal getPesoLordo() {
      return pesoLordo;
   }

   /**
    * setPesoNetto.
    * @param pNetto BigDecimal
    */
   public void setPesoNetto(BigDecimal pNetto) {
      pesoNetto = pNetto;
   }

   /**
    * getPesoNetto.
    * @return BigDecimal
    */
   public BigDecimal getPesoNetto() {
      return pesoNetto;
   }

   /**
    * setDescrModalitaSpedizione.
    * @param descrModSpedizione String
    */
   public void setDescrModalitaSpedizione(String descrModSpedizione) {
      descrModalitaSpedizione = descrModSpedizione;
   }

   /**
    * getDescrModalitaSpedizione.
    * @return String
    */
   public String getDescrModalitaSpedizione() {
      return descrModalitaSpedizione;
   }

   /**
    * setDescrModalitaConsegna.
    * @param descrModConsegna String
    */
   public void setDescrModalitaConsegna(String descrModConsegna) {
      descrModalitaConsegna = descrModConsegna;
   }

   /**
    * getDescrModalitaConsegna.
    * @return String
    */
   public String getDescrModalitaConsegna() {
      return descrModalitaConsegna;
   }

   /**
    * setDescrAspettoEsteriore.
    * @param descrAspEsteriore String
    */
   public void setDescrAspettoEsteriore(String descrAspEsteriore) {
      descrAspettoEsteriore = descrAspEsteriore;
   }

   /**
    * getDescrAspettoEsteriore.
    * @return String
    */
   public String getDescrAspettoEsteriore() {
      return descrAspettoEsteriore;
   }

   /**
    * setDescrCausaleTrasporto.
    * @param descrCauTrasporto String
    */
   public void setDescrCausaleTrasporto(String descrCauTrasporto) {
      descrCausaleTrasporto = descrCauTrasporto;
   }

   /**
    * getDescrCausaleTrasporto.
    * @return String
    */
   public String getDescrCausaleTrasporto() {
      return descrCausaleTrasporto;
   }

   /**
    * setDescrVettore1.
    * @param descrV1 String
    */
   public void setDescrVettore1(String descrV1) {
      descrVettore1 = descrV1;
   }

   /**
    * getDescrVettore1.
    * @return String
    */
   public String getDescrVettore1() {
      return descrVettore1;
   }

   /**
    * setDescrVettore2.
    * @param descrV2 String
    */
   public void setDescrVettore2(String descrV2) {
      descrVettore2 = descrV2;
   }

   /**
    * getDescrVettore2.
    * @return String
    */
   public String getDescrVettore2() {
      return descrVettore2;
   }

   /**
    * setDescrVettore3.
    * @param descrV3 String
    */
   public void setDescrVettore3(String descrV3) {
      this.descrVettore3 = descrV3;
   }

   /**
    * getDescrVettore3.
    * @return String
    */
   public String getDescrVettore3() {
      return descrVettore3;
   }

   /**
    * Metodo aggiunto per gestire la stampa di un singolo documento.
    * @param numeroDoc String
    * @param data java.sql.Date
    * Fix 5987 GMA Aggiunto parametro AnnoDoc
    */
   //public void impostaFiltroNumeroDataDoc(String numeroDoc, java.sql.Date data){
   public void impostaFiltroNumeroDataDoc(String numeroDoc, String annoDoc,java.sql.Date data){
      Vector colonne = getCondizioniWhere().getColonneFiltro();
      for (int i = 0; i < colonne.size(); i++){
         ColonneFiltri colFiltro = (ColonneFiltri)colonne.elementAt(i);
         if (colFiltro.getClassAdName().equals("NumeroDocumento")) {
            //Fix 5987 GMA Inizio
            //colFiltro.setFrom(numeroDoc);
            //colFiltro.setTo(numeroDoc);
            try {
               int size = colFiltro.getAdditionalClassAd().getType().getSize();
               while(annoDoc.length() < size) {

                  annoDoc += " ";
               }
            }
            catch (Exception ex) {}
            //Fix 9786 inizio
            String filtro = annoDoc + ColonneFiltri.ANNO_SEP + numeroDoc;
            CondizioniFiltri.svuotaColonnaFiltro(colFiltro);
            CondizioniFiltri.impostaFiltroFrom(colFiltro, filtro);
            CondizioniFiltri.impostaFiltroTo(colFiltro, filtro);
            /*
        colFiltro.setFrom(annoDoc +  ColonneFiltri.ANNO_SEP + numeroDoc);
        colFiltro.setTo(annoDoc +  ColonneFiltri.ANNO_SEP + numeroDoc);
        //Fix 5987 GMA Fine

        //...FIX 6411 inizio
        //...Imposto questi booleani a false perchè nei test ho verificato che se
        //...è presente l'MDV questi falg potrebbero essere erroneamente impostati a true
        colFiltro.setRangeEsclusione(false);
        colFiltro.setListaEsclusione(false);
        //...FIX 6411 fine
             */
            //Fix 9786 fine
         }
         else if (colFiltro.getClassAdName().equals("DataDocumento")) {
            DateType dt = new DateType();
            //Fix 9786 inizio
            String dataStr = dt.objectToString(data);
            CondizioniFiltri.svuotaColonnaFiltro(colFiltro);
            CondizioniFiltri.impostaFiltroFrom(colFiltro, dataStr);
            CondizioniFiltri.impostaFiltroTo(colFiltro, dataStr);
            /*
        colFiltro.setFrom(dt.objectToString(data));
        colFiltro.setTo(dt.objectToString(data));

        //...FIX 6411 inizio
        //...Imposto questi booleani a false perchè nei test ho verificato che se
        //...è presente l'MDV questi falg potrebbero essere erroneamente impostati a true
        colFiltro.setRangeEsclusione(false);
        colFiltro.setListaEsclusione(true);
        //...FIX 6411 fine
             */
            //Fix 9786 fine
         }
      }
   }

   /**
    * Metodo aggiunto per gestire la stampa di un singolo documento.
    */
   public void impostaOrdinamentoNumeroDoc(){
      Vector colonneSel = new Vector();
      colonneSel.add(cfB);
      getCondizioniOrderBy().setColonneSelezionate(colonneSel);
   }

   /**
    * getNumeroDocumento.
    * @return String
    */
   public String getNumeroDocumento() {
      return iNumeroDocumento;
   }

   /**
    * setNumeroDocumento.
    * @param docKey String
    */
   public void setNumeroDocumento(String docKey) {
      iNumeroDocumento = docKey;
   }

   //27284 inizio
   /**
    * getNumeroDocECommerce.
    * @return String
    */
   public String getNumeroDocECommerce() {
      return iNumeroDocECommerce;
   }

   /**
    * setNumeroDocECommerce.
    * @param docKey String
    */
   public void setNumeroDocECommerce(String docKey) {
  	 iNumeroDocECommerce = docKey;
   }

   public Gwtdo00f getDocECommerce() {
  	 String key = KeyHelper.buildObjectKey(new String[] {getNumeroDocECommerce()});
  	 Gwtdo00f gwtdo00f = null;
  	 try {
  		 gwtdo00f = Gwtdo00f.elementWithKey(key, PersistentObject.NO_LOCK);
  	 }
  	 catch (SQLException e) {
  		 e.printStackTrace(Trace.excStream);
  	 }
  	 return gwtdo00f;
   }
   
   protected void salvaErroriECommerceConvalida(List errConvalida, Gwtdo00f gwtdo00f) throws SQLException{
     if (errConvalida != null && errConvalida.size() > 0) {
       for(int iErr = 0; iErr < errConvalida.size(); iErr++)
           compilaGwErrorImpTes((ErrorMessage)errConvalida.get(iErr), gwtdo00f);
     }
   }

   protected GwErrImpTesDoc compilaGwErrorImpTes(ErrorMessage errMess, Gwtdo00f gwtdo00f) throws SQLException{
     GwErrImpTesDoc gwError = (GwErrImpTesDoc)Factory.createObject(GwErrImpTesDoc.class);
     gwError.setIdAzienda(gwtdo00f.getToidaz());
     gwError.setFonteOrigine(gwtdo00f.getTofoor());
     gwError.setDataCarr(gwtdo00f.getTocard());
     gwError.setProgCarr(gwtdo00f.getTocarp());
     String errore = errMess.getText();
     if(errore.length() > 50)
       errore = errore.substring(0, 50);
     gwError.setDescrRidotta(errore);
     gwError.setDescrizione(errMess.getAttOrGroupName() !=null ? errMess.getAttOrGroupName() + ": " + errMess.getLongText() : errMess.getLongText());
     //getLog().appendMessage(errMess.getLongText(), true);
     gwError.save();
     return gwError;
   }   
   //27284 fine
   
   /**
    * riempiParametriDocumento.
    * @throws Exception
    */
   public void riempiParametriDocumento() throws Exception{
      DocumentoVendita docVen = DocumentoVendita.elementWithKey(getNumeroDocumento(), PersistentObject.NO_LOCK);
      impostaOrdinamentoNumeroDoc();
      //Fix 5987 GMA Inizio
      //impostaFiltroNumeroDataDoc(docVen.getNumeroDocumento(), docVen.getDataDocumento());
      impostaFiltroNumeroDataDoc(docVen.getNumeroDocumento(), docVen.getAnnoDocumento(),docVen.getDataDocumento());
   }

   /**
    * getDescrizioneInLinguaCorrente
    * @param descrInLingua DescrizioneInLingua
    * @return String
    */
   public String getDescrizioneInLinguaCorrente(DescrizioneInLingua descrInLingua) {
      return ImportiDocumentoOrdineUtil.getDescrizioneInLingua(descrInLingua, lingua);
   }

   //...FIX 1634 inizio

   /**
    * Valorizza l'attributo.
    * @param RagioneSocaleDest String
    */
   public void setRagioneSocaleDest(String RagioneSocaleDest) {
      iRagioneSocaleDest = RagioneSocaleDest;
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getRagioneSocaleDest() {
      return iRagioneSocaleDest;
   }

   /**
    * Valorizza l'attributo.
    * @param IndirizzoDestinatario String
    */
   public void setIndirizzoDestinatario(String IndirizzoDestinatario) {
      iIndirizzoDestinatario = IndirizzoDestinatario;
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getIndirizzoDestinatario() {
      return iIndirizzoDestinatario;
   }

   /**
    * Valorizza l'attributo.
    * @param LocalitaDestinatario String
    */
   public void setLocalitaDestinatario(String LocalitaDestinatario) {
      iLocalitaDestinatario = LocalitaDestinatario;
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getLocalitaDestinatario() {
      return iLocalitaDestinatario;
   }

   /**
    * Valorizza l'attributo.
    * @param CAPDestinatario String
    */
   public void setCAPDestinatario(String CAPDestinatario) {
      iCAPDestinatario = CAPDestinatario;
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getCAPDestinatario() {
      return iCAPDestinatario;
   }

   /**
    * Valorizza l'attributo.
    * @param destinatario ClienteVendita
    */
   public void setClienteDestinatario(ClienteVendita destinatario) {
      String idAzienda = null;
      if (modalitaSpedizione != null)
         idAzienda = KeyHelper.getTokenObjectKey(iClienteDestinatario.getKey(), 1);
      setIdAziendaInternal(idAzienda);
      iClienteDestinatario.setObject(destinatario);
   }

   /**
    * Restituisce l'attributo.
    * @return ClienteVendita
    */
   public ClienteVendita getClienteDestinatario() {
      return (ClienteVendita)iClienteDestinatario.getObject();
   }

   /**
    * setDestinatarioKey
    * @param key String
    */
   public void setClienteDestinatarioKey(String key) {
      iClienteDestinatario.setKey(key);
      String idAzienda = null;
      if (modalitaSpedizione != null)
         idAzienda= KeyHelper.getTokenObjectKey(iClienteDestinatario.getKey(), 1);
      setIdAziendaInternal(idAzienda);
   }

   /**
    * getDestinatarioKey
    * @return String
    */
   public String getClienteDestinatarioKey() {
      return iClienteDestinatario.getKey();
   }

   /**
    * Valorizza l'attributo.
    * @param rDenAbt String
    */
   public void setIdDenAbt(String rDenAbt) {
      String key = iClienteDestinatario.getKey();
      iClienteDestinatario.setKey(KeyHelper.replaceTokenObjectKey(key, 2, rDenAbt));
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getIdDenAbt() {
      String key = iClienteDestinatario.getKey();
      String objRDenAbt = KeyHelper.getTokenObjectKey(key, 2);
      return objRDenAbt;
   }

   /**
    * Valorizza l'attributo.
    * @param indirizzo Indirizzo
    */
   public void setIndirizzo(Indirizzo indirizzo) {
      iIndirizzo.setObject(indirizzo);
   }

   /**
    * Restituisce l'attributo.
    * @return Indirizzo
    */
   public Indirizzo getIndirizzo() {
      return (Indirizzo)iIndirizzo.getObject();
   }

   /**
    * setIndirizzoKey
    * @param key String
    */
   public void setIndirizzoKey(String key) {
      iIndirizzo.setKey(key);
   }

   /**
    * getIndirizzoKey
    * @return String
    */
   public String getIndirizzoKey() {
      return iIndirizzo.getKey();
   }

   /**
    * Valorizza l'attributo.
    * @param rAnagrafico Integer
    */
   public void setIdAnagrafico(Integer rAnagrafico) {
      String key = iIndirizzo.getKey();
      iIndirizzo.setKey(KeyHelper.replaceTokenObjectKey(key, 1, rAnagrafico));
   }

   /**
    * Restituisce l'attributo.
    * @return Integer
    */
   public Integer getIdAnagrafico() {
      String key = iIndirizzo.getKey();
      String objRAnagrafico = KeyHelper.getTokenObjectKey(key, 1);
      return KeyHelper.stringToIntegerObj(objRAnagrafico);
   }

   /**
    * Valorizza l'attributo.
    * @param rSequenzaInd BigDecimal
    */
   public void setIdSequenzaInd(BigDecimal rSequenzaInd) {
      String key = iIndirizzo.getKey();
      iIndirizzo.setKey(KeyHelper.replaceTokenObjectKey(key, 2, rSequenzaInd));
   }

   /**
    * Restituisce l'attributo.
    * @return BigDecimal
    */
   public java.math.BigDecimal getIdSequenzaInd() {
      String key = iIndirizzo.getKey();
      String objRSequenzaInd = KeyHelper.getTokenObjectKey(key, 2);
      return KeyHelper.stringToBigDecimal(objRSequenzaInd);
   }

   /**
    * Valorizza l'attributo.
    * @param nazione Nazione
    */
   public void setNazione(Nazione nazione) {
      iNazione.setObject(nazione);
   }

   /**
    * Restituisce l'attributo.
    * @return Nazione
    */
   public Nazione getNazione() {
      return (Nazione)iNazione.getObject();
   }

   /**
    * setNazioneKey
    * @param key String
    */
   public void setNazioneKey(String key) {
      iNazione.setKey(key);
   }

   /**
    * getNazioneKey
    * @return String
    */
   public String getNazioneKey() {
      return iNazione.getKey();
   }

   /**
    * Valorizza l'attributo.
    * @param rNazioneDen String
    */
   public void setIdNazioneDen(String rNazioneDen) {
      iNazione.setKey(rNazioneDen);
      String key1 = getProvinciaKey();
      iProvincia.setKey(KeyHelper.replaceTokenObjectKey(key1, 1, rNazioneDen));
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getIdNazioneDen() {
      String key = iNazione.getKey();
      return key;
   }

   /**
    * Valorizza l'attributo.
    * @param provincia Provincia
    */
   public void setProvincia(Provincia provincia) {
      this.iProvincia.setObject(provincia);
   }

   /**
    * Restituisce l'attributo.
    * @return Provincia
    */
   public Provincia getProvincia() {
      return (Provincia)iProvincia.getObject();
   }

   /**
    * setProvinciaKey
    * @param key String
    */
   public void setProvinciaKey(String key) {
      iProvincia.setKey(key);
   }

   /**
    * getProvinciaKey
    * @return String
    */
   public String getProvinciaKey() {
      return iProvincia.getKey();
   }

   /**
    * Valorizza l'attributo.
    * @param rProvinciaDen String
    */
   public void setIdProvinciaDen(String rProvinciaDen) {
      String key = iProvincia.getKey();
      iProvincia.setKey(KeyHelper.replaceTokenObjectKey(key, 2, rProvinciaDen));
   }

   /**
    * Restituisce l'attributo.
    * @return String
    */
   public String getIdProvinciaDen() {
      String key = iProvincia.getKey();
      String objRProvinciaDen = KeyHelper.getTokenObjectKey(key, 2);
      return objRProvinciaDen;
   }

   //...FIX 1634 fine

// Modifica EXP_OB ini
   /**
    * @param docOMNI DocOmni
    * Inserisce i dati nella tabella DOC_PDF per Omnibusiness
    */
   public void inserisciDatiDocPdf(DocOmni docOMNI) {
      DocPdf docPDF = null;
      String filePDF = null;
      String dataDocumento = null;
      String idDocumento = null;

      if (testataBolla.getNumeroBolla() != null) {
         idDocumento = testataBolla.getNumeroBolla().trim();
         dataDocumento = testataBolla.getDataBolla().toString();
      } else {
         idDocumento = testataBolla.getIdNumeroDoc().trim();
         dataDocumento = testataBolla.getDataDoc().toString();
      }
      String[] docPDFKey = {docOMNI.getIdAzienda(),
            docOMNI.getCodStampa(),
            String.valueOf(testataBolla.getTipoClifor()),
            testataBolla.getCodClifor(),
            dataDocumento,
            idDocumento,
      "-"};
      try {
         docPDF = DocPdf.elementWithKey(KeyHelper.buildObjectKey(docPDFKey), DocPdf.NO_LOCK);
      } catch (Exception eDocPDF) {
         eDocPDF.printStackTrace();
      }
      if (docPDF == null) {
         docPDF = new DocPdf();
         docPDF.setKey(KeyHelper.buildObjectKey(docPDFKey));
         docPDF.setDataCreazione(new java.sql.Date(System.currentTimeMillis()));
         docPDF.setOraCreazione(new Time(new java.sql.Date(System.currentTimeMillis()).getTime()));
      }
      docPDF.setStato(controlloStato(testataBolla.getStato()));
      String ragSoc = testataBolla.getRagioneSoc();
      if(ragSoc != null && ragSoc.length() > 40)
         ragSoc = ragSoc.substring(0, 40);
      docPDF.setRagioneSociale(ragSoc);
      docPDF.setDati1(testataBolla.getLocalita());
//    Fix 02917 ini
//    if (testataBolla.getDesCauTrasporto() != null) {
//    docPDF.setDati2(testataBolla.getDesCauTrasporto());
//    } else {
//    docPDF.setDati2(testataBolla.getDesCauDoc());
//    }
      String causale = "";
      if (testataBolla.getDesCauTrasporto() != null || testataBolla.getRCauTrasporto() != null) {
         if (testataBolla.getRCauTrasporto() == null) {
            causale = testataBolla.getDesCauTrasporto();
         } else if (testataBolla.getDesCauTrasporto() == null) {
            causale = testataBolla.getRCauTrasporto();
         } else {
            causale = testataBolla.getRCauTrasporto() + " - " +  testataBolla.getDesCauTrasporto();
         }
      } else if (testataBolla.getRCauDoc() != null || testataBolla.getDesCauDoc() != null) {
         if (testataBolla.getRCauDoc() == null) {
            causale = testataBolla.getDesCauDoc();
         } else if (testataBolla.getDesCauDoc() == null) {
            causale = testataBolla.getRCauDoc();
         } else {
            causale = testataBolla.getRCauDoc() + " - " +  testataBolla.getDesCauDoc();
         }
      }
      docPDF.setDati2(causale.trim());
//    Fix 02917 fin
      if (testataBolla.getTimestampAgg() != null) {
         docPDF.setDataAggiorn(java.sql.Date.valueOf(testataBolla.getTimestampAgg().toString().substring(0, 10)));
         docPDF.setOraAggiornamento(new Time(testataBolla.getTimestampAgg().getTime()));
      } else {
         docPDF.setDataAggiorn(new java.sql.Date(System.currentTimeMillis()));
         docPDF.setOraAggiornamento(new Time(new java.sql.Date(System.currentTimeMillis()).getTime()));
      }
      // Fix 3039 ini
      docPDF.setFlag1('1');
      docPDF.setFlag10(TipiAllegatiDoc.PDF_OB);
      docPDF.setStatoEMail('1');
      // Fix 3039 fin
      docPDF.setTimestamp(new Timestamp(System.currentTimeMillis()));

      try {
         filePDF = printToolInterface.exportAvailableReport(availableReport);
         docPDF.setAbsoluteFileNamePDF(filePDF);
         docPDF.save();
      } catch (Exception eDocPDF) {
         eDocPDF.printStackTrace();
      }
      //Fix 5055 PM Inizio
      finally
      {
         File pdf = new File(filePDF);
         boolean d = pdf.delete();
      }
//    Fix 5055 PM Fine

   }

   // Fix 3039 ini
   /**
    * @param stato char
    * @return statoChar char
    * converte lo stato per le tabelle di OmniBusiness
    */
   public char controlloStato(char stato) {
      char statoChar = ' ';
      if (stato == 'V') {
         statoChar = ' ';
      } else if (stato == 'I') {
         statoChar = 'S';
      } else if ((stato == 'S') || (stato == 'A')) {
         statoChar = stato;
      }
      return statoChar;
   }
   // Fix 3039 fin
// Modifica EXP_OB fin

// MG FIX 2783
// MG FIX 3046
   /*
  protected static final String selectDocStr = "SELECT " + DocumentoVenditaTM.ID_AZIENDA + "," + DocumentoVenditaTM.ID_ANNO_DOC + "," + DocumentoVenditaTM.ID_NUMERO_DOC + " FROM " + DocumentoVenditaTM.TABLE_NAME +
                                " WHERE " + DocumentoVenditaTM.ID_AZIENDA + " = ? " +
                                " AND " + DocumentoVenditaTM.ANNO_BOLLA + " = ? " +
                                " AND " + DocumentoVenditaTM.NUMERO_BOLLA + " = ? ";
    */
   protected static final String selectDocStr = "SELECT " + DocumentoVenditaTM.ID_AZIENDA + "," + DocumentoVenditaTM.ID_ANNO_DOC + "," + DocumentoVenditaTM.ID_NUMERO_DOC + " FROM " + DocumentoVenditaTM.TABLE_NAME +
   " WHERE " + DocumentoVenditaTM.ID_AZIENDA + " = ? " +
   " AND " + DocumentoVenditaTM.ANNO_BOLLA + " = ? " +
   " AND " + DocumentoVenditaTM.NUMERO_BOLLA + " = ? " +
// MG FIX 3825
   //" AND " + DocumentoVenditaTM.TIPO_BOLLA + " <> '" + TipoBolla.FATTURA_ACCOMPAGNATORIA + "'" +//Fix 17495
   " AND " + DocumentoVenditaTM.TIPO_BOLLA + " = ? " + //Fix 17495
// MG FIX 3825

   " AND (" + DocumentoVenditaTM.ID_AZIENDA + " <> ? " +
   " OR " + DocumentoVenditaTM.ID_ANNO_DOC + " <> ? " +
   " OR " + DocumentoVenditaTM.ID_NUMERO_DOC + " <> ? )";
// MG FIX 3046

   protected static final CachedStatement selectDocStmt = new CachedStatement(selectDocStr);

   protected static synchronized boolean controllaProgressivo(DocumentoVendita docVen) throws SQLException{
      boolean ok = true;
      PreparedStatement ps;
      ps = selectDocStmt.getStatement();
//    Fix 6980 PM inizio
//    ps.setString(1,docVen.getIdAzienda());
//    ps.setString(2,docVen.getAnnoBolla());
//    ps.setString(3,docVen.getNumeroBolla());
//    MG FIX 3046
//    ps.setString(4,docVen.getIdAzienda());
//    ps.setString(5,docVen.getAnnoDocumento());
//    ps.setString(6,docVen.getNumeroDocumento());
//    MG FIX 3046
      Database db = ConnectionManager.getCurrentDatabase();
      db.setString(ps, 1, docVen.getIdAzienda());
      db.setString(ps, 2, docVen.getAnnoBolla());
      db.setString(ps, 3, docVen.getNumeroBolla());
       //Fix 17495 inizio
      db.setString(ps, 4, docVen.getTipoBolla()+"");
      db.setString(ps, 5, docVen.getIdAzienda());
      db.setString(ps, 6, docVen.getAnnoDocumento());
      db.setString(ps, 7, docVen.getNumeroDocumento());
      /*db.setString(ps, 4, docVen.getIdAzienda());
      db.setString(ps, 5, docVen.getAnnoDocumento());
      db.setString(ps, 6, docVen.getNumeroDocumento());
      */
      //Fix 17495 fine
      // Fix 6980 PM Fine
      ResultSet rs = ps.executeQuery();
      while (rs.next())
         ok = false;
      rs.close();
      return ok;
   }
// MG FIX 2783


// MG FIX 2831
   protected void riempiReportDdtBollaRigaRifOrdine(DocumentoVenditaRiga docVenRiga, int numTestata) {
      //...Creo un oggetto di tipo ReportDdtBollaRiga
      ReportDdtBollaRiga rigaBolla = (ReportDdtBollaRiga)Factory.createObject(ReportDdtBollaRiga.class.getName());

      // dati obbligatori
      rigaBolla.setBatchJobId(testataBolla.getBatchJobId());
      //rigaBolla.setReportNr(1);//Fix 14762
      rigaBolla.setReportNr(reportNr);//Fix 14762
      rigaBolla.setRigaJobId(numTestata);
      rigaBolla.setDetRigaJob(++iContatoreRighe);
      // CON QUESTO TIPO RIGA VIENE SEMPRE STAMPATA
      rigaBolla.setTipoRigaReport(ReportDdtBollaRiga.TIPO_RIGA_COMMENTO);
      rigaBolla.setStatoAvanzamento(docVenRiga.getStatoAvanzamento());
      rigaBolla.setRAzienda(docVenRiga.getIdAzienda());
      rigaBolla.setStatoSaldo(docVenRiga.isRigaSaldata());
      rigaBolla.setIdAnnoDoc(docVenRiga.getAnnoDocumento());
      rigaBolla.setIdNumeroDoc(docVenRiga.getNumeroDocumento());
      rigaBolla.setIdRigaDoc(docVenRiga.getNumeroRigaDocumento());
      rigaBolla.setIdDetRigaDoc(new Integer(0));
      //Fix 24719 inizio
      if(docVenRiga.getTestata() != null)
        rigaBolla.setDataDoc(docVenRiga.getTestata().getDataDocumento());
      //Fix 24719 fine
      rigaBolla.setSplRiga(docVenRiga.RIGA_PRIMARIA);
//    correz. FIX 2831
      rigaBolla.setTipoRiga(docVenRiga.getTipoRiga());
//    correz. FIX 2831

//    MG FIX 9478 inizio
      rigaBolla.setRAnnoOrd(docVenRiga.getRAnnoOrd());
      rigaBolla.setRNumeroOrd(docVenRiga.getRNumeroOrd());
      rigaBolla.setRRigaOrd(new Integer(0));
      rigaBolla.setRDetRigaOrd(new Integer(0));
//    MG FIX 9478 fine

      rigaBolla.setStato(docVenRiga.getDatiComuniEstesi().getStato());
      rigaBolla.setRUtenteCrz(docVenRiga.getDatiComuniEstesi().getIdUtenteCrz());
      rigaBolla.setRUtenteAgg(docVenRiga.getDatiComuniEstesi().getIdUtenteAgg());
      rigaBolla.setTimestamp(docVenRiga.getDatiComuniEstesi().getTimestamp());
      rigaBolla.setTimestampAgg(docVenRiga.getDatiComuniEstesi().getTimestampAgg());

      // commento
      rigaBolla.setCommenti(getStringaRiferimentoOrdine(docVenRiga));

      try {
         int rcr = rigaBolla.save();
      }
      catch(Exception e) {
         e.printStackTrace(Trace.excStream);
      }
   }

   protected OrdineVendita getOrdineRiga(DocumentoVenditaRiga riga) {
      String keyItems[] = {riga.getIdAzienda(), riga.getRAnnoOrd(), riga.getRNumeroOrd()};
      String key = KeyHelper.buildObjectKey(keyItems);
      OrdineVendita ordVen = null;
      try {
         ordVen = (OrdineVendita)OrdineVendita.elementWithKey(OrdineVendita.class, key, PersistentObject.NO_LOCK);
      }
      catch (Exception e) {
         e.printStackTrace();
      }
      return ordVen;
   }


   protected String getStringaRiferimentoOrdine(DocumentoVenditaRiga riga) {
      if (riga.getRNumeroOrd() == null)
         return ResourceLoader.getString(FILE_PROPERTIES, "RigaIntegrazioneOrdini",lingua);

      String strOrdine = null;
      if (ordVenTes != null) {
         String vsRifDataOrdine;
         if (ordVenTes.getDataDocumento() ==  null)
            vsRifDataOrdine = "";
         else  {
            DateType type = new DateType();
            vsRifDataOrdine = type.objectToString(ordVenTes.getDataDocumento());
         }
         strOrdine = ResourceLoader.getString(FILE_PROPERTIES, "Ordine",lingua) +
         " " + riga.getRAnnoOrd() + " " +
         riga.getRNumeroOrd() + " " +
         ResourceLoader.getString(FILE_PROPERTIES, "RifData",lingua) + " "  +
         vsRifDataOrdine;

         String strOrdineIntestatario = null;
         String vsRif = ordVenTes.getNumeroOrdineIntestatario ();
         if (vsRif != null) {
            String vsRifData;
            if (ordVenTes.getDataOrdineIntestatario() == null)
               vsRifData = "";
            else {
               DateType type = new DateType();
               vsRifData = type.objectToString(ordVenTes.getDataOrdineIntestatario());
            }
            strOrdineIntestatario = ResourceLoader.getString(FILE_PROPERTIES, "RifOrdine",lingua) + " "  +
            vsRif + " " +
            ResourceLoader.getString(FILE_PROPERTIES, "RifData",lingua) + " "  +
            vsRifData;
         }

         if (strOrdineIntestatario != null)
            strOrdine += "\n" + strOrdineIntestatario;
      }
      return strOrdine;
   }

// MG FIX 2831

// MG FIX 03519 ini
   /** Metodo da utilizzare nella personalizzazione dei dati rpt righe.
    * persRiempiReportDdtBollaRiga.
    * @param docVenRiga DocumentoVenditaRiga
    * @param docVenTes DocumentoVendita
    * @param rptDdtBollaRiga ReportDdtBollaRiga
    * @return rptDdtBollaRigaNew ReportDdtBollaRiga
    */
   public ReportDdtBollaRiga persRiempiReportDdtBollaRiga(DocumentoVenditaRiga docVenRiga, DocumentoVendita docVenTes, ReportDdtBollaRiga rptDdtBollaRiga) {

      // Implementare in caso di variazioni sulla bolla(Presonalizzazioni)

      return rptDdtBollaRiga;
   }

   /** Metodo da utilizzare nella personalizzazione dei dati rpt testate.
    * persRiempiReportDdtBollaTestata
    * @param docVenTes DocumentoVendita
    * @param rptDdtBollaTes ReportDdtBollaTestata
    * @return rptDdtBollaTesNew ReportDdtBollaTestata
    */
   public ReportDdtBollaTestata persRiempiReportDdtBollaTestata(DocumentoVendita docVenTes, ReportDdtBollaTestata rptDdtBollaTes){

      // Implementare in caso di variazioni sulla bolla(Presonalizzazioni)

      return rptDdtBollaTes;
   }
// MG FIX 03519 fin

   //Fix 4094 BP ini...
   public DocumentoVendita getDocumentoVendita() {
      return this.docVenTes;
   }
   //Fix 4094 BP fine.

// Fix 5055 PM Inizio
   protected void generaPDFPerECommerce(String s) throws SQLException
   {
      DocOmni docOmni = new DocOmni();
      String[] docOmniKey = {Azienda.getAziendaCorrente(),
            entity.getId(),
            task.getId()};
      docOmni = DocOmni.elementWithKey(KeyHelper.buildObjectKey(docOmniKey), DocOmni.NO_LOCK);

      if (docOmni != null && docOmni.getStato() == DatiComuniEstesi.VALIDO)
      {
         String whereCondNew = s;
         CrystalReportsSettingTransformer docSettingTrasf = new CrystalReportsSettingTransformer();
         whereCondNew = whereCondNew + " AND " + docSettingTrasf.buildEqualsElement(ReportDdtBollaTestataTM.TABLE_NAME, ReportDdtBollaTestataTM.RIGA_JOB_ID, String.valueOf(testataBolla.getRigaJobId()));
         availableReport.setWhereCondition(whereCondNew);
         inserisciDatiDocPdf(docOmni);
         ConnectionManager.commit();
         availableReport.setWhereCondition(s);
      }

   }
// Fix 5055 PM Fine


   //Fix 6177 - inizio
   /**
    * Crea la riga di tipo MATRICOLE
    * @param rigaLotto Riga lotto contenente i dati da inserire nell'oggetto
    *        ReportDdtBollaRiga
    * @param riga Riga documento contenente i dati da inserire nell'oggetto
    *        ReportDdtBollaRiga
    * @param esposizMatric Tipo di esposizione delle matricole nel report (cfr.
    *        Pers. Dati Magazzino)
    * @throws Exception
    */
   protected void riempiReportDdtBollaRigaMatricole(DocumentoRigaLotto rigaLotto, DocumentoVenditaRiga riga, char esposizMatric) throws Exception {
      String stringaMatric = getStringaMatricole(rigaLotto, esposizMatric);
      if (stringaMatric.length() > 0) {
         ReportDdtBollaRiga rigaBolla = (ReportDdtBollaRiga)Factory.createObject(ReportDdtBollaRiga.class.getName());
         rigaBolla.setBatchJobId(testataBolla.getBatchJobId());
         rigaBolla.setReportNr(testataBolla.getReportNr());
         rigaBolla.setRigaJobId(testataBolla.getRigaJobId());
         rigaBolla.setDetRigaJob(++iContatoreRighe);
         rigaBolla.setTipoRigaReport(ReportDdtBollaRiga.TIPO_RIGA_MATRICOLE);
         rigaBolla.setStatoAvanzamento(rigaLotto.getStatoAvanzamento());
         rigaBolla.setRAzienda(rigaLotto.getIdAzienda());
         rigaBolla.setStatoSaldo(riga.isRigaSaldata());
         rigaBolla.setIdAnnoDoc(rigaLotto.getAnnoDocumento());
         rigaBolla.setIdNumeroDoc(rigaLotto.getNumeroDocumento());
         rigaBolla.setIdRigaDoc(rigaLotto.getNumeroRigaDocumento());
         rigaBolla.setIdDetRigaDoc(rigaLotto.getDettaglioRigaDocumento());
         //Fix 24719 inizio
         if (riga.getTestata().getDataDocumento() != null)
           rigaBolla.setDataDoc(riga.getTestata().getDataDocumento());
         //Fix 24719 fine
         rigaBolla.setSplRiga(riga.getSpecializzazioneRiga());
         rigaBolla.setTipoRiga(riga.getTipoRiga());
         rigaBolla.setRArticolo(rigaLotto.getIdArticolo());
         rigaBolla.setIdLotto(rigaLotto.getIdLotto());
         rigaBolla.setStato(riga.getDatiComuniEstesi().getStato());
         rigaBolla.setRUtenteCrz(riga.getDatiComuniEstesi().getIdUtenteCrz());
         rigaBolla.setRUtenteAgg(riga.getDatiComuniEstesi().getIdUtenteAgg());
         rigaBolla.setTimestamp(riga.getDatiComuniEstesi().getTimestamp());
         rigaBolla.setTimestampAgg(riga.getDatiComuniEstesi().getTimestampAgg());
         rigaBolla.setCommenti(stringaMatric);
         rigaBolla.save();
      }
   }


   /**
    * Compone il commento da inserire nella riga di tipo MATRICOLE nel report.
    * Tale commento sarà composto da un elenco di codici matricole affiancati o
    * incolonnati in base all'impostazione effettuata in Pers. Dati Magazzino
    * @param rigaLotto Riga per cui verificare se esistono movimentazioni di
    *        matricole associate
    * @param esposizMatric Tipo di esposizione delle matricole nel report (cfr.
    *        Pers. Dati Magazzino)
    * @return La stringa formattata
    * @throws Exception
    */
   protected String getStringaMatricole(DocumentoRigaLotto rigaLotto, char esposizMatric) throws Exception {
      StringBuffer sb = new StringBuffer();

      List movimStorMatr =
         //StoricoMatricola.getMovimentiStoricoMatricolaRigaLotto(//Fix 33694
         StoricoMatricola.getMovimentiStoricoMatricolaRigaLotto_Tipo(//Fix 33694	    	
               rigaLotto.getAnnoDocumento(),
               rigaLotto.getNumeroDocumento(),
               rigaLotto.getNumeroRigaDocumento().toString(),
               rigaLotto.getDettaglioRigaDocumento().toString(),
               rigaLotto.getIdArticolo(),
               rigaLotto.getIdLotto()
               ,StoricoMatricola.TPDOC_STORMAT_DOCVEN //Fix 33694
         );
      Iterator iter = movimStorMatr.iterator();
      while (iter.hasNext()) {
         StoricoMatricola sm = (StoricoMatricola)iter.next();
         switch (esposizMatric) {
         case PersDatiMagazzino.MATR_ESP_STAMPE_AFFIANCATE:
            sb.append(sm.getIdMatricola());
            sb.append(", ");
            break;
         case PersDatiMagazzino.MATR_ESP_STAMPE_INCOLONNATE:
            sb.append(sm.getIdMatricola());
            sb.append("\n");
            break;
         }
      }
   	  //Fix 23367 - inizio
      //if (esposizMatric == PersDatiMagazzino.MATR_ESP_STAMPE_AFFIANCATE) {
      if (sb.length() >= 2 && esposizMatric == PersDatiMagazzino.MATR_ESP_STAMPE_AFFIANCATE) {
   	  //Fix 23367 - fine
         sb.setLength(sb.length() - 2);
      }

      return sb.toString();
   }
   //Fix 6177 - fine

// MG FIX 9846 inizio
   protected String getDesExtArt(ArticoloCliente artCli, Articolo articolo) {
      return ImportiDocumentoOrdineUtil.getDesExtSoloInLingua(artCli!=null ? artCli.getDescrizioneEst() : null,
            articolo.getDescrizioneArticoloNLS(), lingua);
   }
// MG FIX 9846 fine

// MG FIX 10728 inizio
   protected ClienteVendita getClienteFatturazione(DocumentoVendita docVen) {
//    return (docVen.getClienteFatturazione() != null) ? docVen.getClienteFatturazione() : docVen.getCliente();
      if (docVen.getCondizioneFatturazione() == ClienteVendita.CLIENTE_FATTURATO && docVen.getClienteFatturazione() != null)
         return docVen.getClienteFatturazione();
      return docVen.getCliente();

   }
// MG FIX 10728 fine

        //fix 11267
   public SchedaDiTrasporto getSchedaDiTrasporto() {
      return iSchedaDiTrasporto;
   }

   public DocumentoVendita creaSchedaDiTraporto(DocumentoVendita docVenTes) {
      docVenTes.getSchedaDiTrasporto().setCommittente(getSchedaDiTrasporto().getCommittente());
      docVenTes.getSchedaDiTrasporto().setDesCommittente(getSchedaDiTrasporto().getDesCommittente());
      docVenTes.getSchedaDiTrasporto().setCaricatore(getSchedaDiTrasporto().getCaricatore());
      docVenTes.getSchedaDiTrasporto().setDesCaricatore(getSchedaDiTrasporto().getDesCaricatore());
      docVenTes.getSchedaDiTrasporto().setProprietario(getSchedaDiTrasporto().getProprietario());
      docVenTes.getSchedaDiTrasporto().setDesProprietario(getSchedaDiTrasporto().getDesProprietario());
      docVenTes.getSchedaDiTrasporto().setDichiarazioni(getSchedaDiTrasporto().getDichiarazioni());
      docVenTes.getSchedaDiTrasporto().setRTipoMerce(getSchedaDiTrasporto().getRTipoMerce());
      if(getSchedaDiTrasporto().getRTipoMerce() != null)
         docVenTes.getSchedaDiTrasporto().setDescrMerce(getSchedaDiTrasporto().getTipologieMerce().getDescrizione().getDescrizione());
      docVenTes.getSchedaDiTrasporto().setLuogoCarico(getSchedaDiTrasporto().getLuogoCarico());
      docVenTes.getSchedaDiTrasporto().setLuogoScarico(getSchedaDiTrasporto().getLuogoScarico());
      docVenTes.getSchedaDiTrasporto().setOsservazioni(getSchedaDiTrasporto().getOsservazioni());
      docVenTes.getSchedaDiTrasporto().setIstruzioni(getSchedaDiTrasporto().getIstruzioni());
      docVenTes.getSchedaDiTrasporto().setLuogoCompilazione(getSchedaDiTrasporto().getLuogoCompilazione());
      docVenTes.getSchedaDiTrasporto().setDataCompilazione(getSchedaDiTrasporto().getDataCompilazione());
      docVenTes.getSchedaDiTrasporto().setCompilatore(getSchedaDiTrasporto().getCompilatore());
      return docVenTes;
   }


   public String getTargaMezzo()
   {
      return iTargaMezzo;
   }

   public void setTargaMezzo(String targaMezzo)
   {
      iTargaMezzo = targaMezzo;
   }
       //fine 11267

//MG FIX 11265 inizio
   protected int riempiDatiSchedaTrasporto(SchedaDiTrasporto sdt, ReportDdtBollaTestata testataBolla) {
      if (testataBolla.getDesVettore1() == null ||
            testataBolla.getDesVettore1().equals(""))
         return 0;
      if (sdt == null)
         return 0;
      ReportDdtSchedaTrasporto rptSdt = (ReportDdtSchedaTrasporto)Factory.createObject(ReportDdtSchedaTrasporto.class);
      rptSdt.setBatchJobId(testataBolla.getBatchJobId());
      rptSdt.setReportNumber(testataBolla.getReportNr());
      rptSdt.setRigaJobId(testataBolla.getRigaJobId());
      rptSdt.setDataDoc(docVenTes.getDataDocumento());
      rptSdt.setNumeroDocFmt(docVenTes.getNumeroDocumentoFormattato());
      rptSdt.setDataBolla(testataBolla.getDataDoc());
      rptSdt.setIdAnnoBolla(testataBolla.getIdAnnoDoc());
      rptSdt.setNumeroBolla(testataBolla.getIdNumeroDoc());
      rptSdt.riempiDatiSchedaTrasporto(sdt);
      int rcr = ErrorCodes.OK;
      try {
         rcr = rptSdt.save();
         if (rcr < ErrorCodes.OK)
            output.println("\nErrore " + rcr  + " in save record dati scheda di trasporto");
         else // Fix 13863
            testataBolla.setRptDdtSdt(rptSdt); // Fix 13863
      }
      catch(Exception e) {
         e.printStackTrace(Trace.excStream);
         rcr = -1;
      }
      return rcr;
   }
//MG FIX 11265 fine

//MG FIX 11553 inizio
   protected String getSintesiConfigurazione(Configurazione cfg, boolean rigaPrimaria) {
      String result = null;
      if (cfg != null && cfg.getIdConfigurazione().intValue() != 0)
         result = cfg.elaboraSintesiPerStampeDettConfig(
               entity.getId(),
               lingua,
               8000,
               rigaPrimaria ? DocumentoBaseRiga.RIGA_PRIMARIA : DocumentoBaseRiga.RIGA_SECONDARIA_PER_COMPONENTE);
      return result;
   }
//MG FIX 11553 fine

  //----------------Fix 11723
   public Vector checkAll(BaseComponentsCollection bcc) {
      Vector errors = super.checkAll(bcc);
      ErrorMessage error = null;
      error = checkBloccoEvasione();
      if (error != null)
         errors.add(error);
      //Fix 18712 inizio
      error = checkPeriodoFiscaleChiuso();
      if (error != null)
         errors.add(error);
      //Fix 18712 fine 
      //Fix 37772 Inizio
      ErrorMessage errBene = checkBeneLocazione();
      if (errBene != null)
    	  errors.add(errBene);
      //Fix 37772 Fine
      return errors;
   }

   public ErrorMessage checkBloccoEvasione() {
      if(getAzione() != ReportDdtBollaTestata.STAMPA) return null;
      if (getNumeroDocumento() != null && !getNumeroDocumento().equals("") && !getNumeroDocumento().equals("null")) {
         try {
            DocumentoVendita docVen = DocumentoVendita.elementWithKey(getNumeroDocumento(), PersistentObject.NO_LOCK);
            //Fix 15251 PM >
            /*if (docVen.getCliente() != null && docVen.getCliente().getBloccoEvasione() != null &&
                  docVen.getCliente().getBloccoEvasione().getTipoBlocco() == DocEvaVen.BL_AMMINISTRATIVO)
               return new ErrorMessage("THIP30T146");*/

            PersDatiGen pdg = PersDatiGen.getCurrentPersDatiGen();
      	    if ((pdg != null && pdg.isFidoSuClienteFatturazione() && docVen.getClienteFatturazione() != null && docVen.getClienteFatturazione().getBloccoEvasione() != null &&
                 docVen.getClienteFatturazione().getBloccoEvasione().getTipoBlocco() == DocEvaVen.BL_AMMINISTRATIVO)
                 ||
		 (docVen.getCliente() != null && docVen.getCliente().getBloccoEvasione() != null &&
                 docVen.getCliente().getBloccoEvasione().getTipoBlocco() == DocEvaVen.BL_AMMINISTRATIVO))
		 return new ErrorMessage("THIP30T146");
            // Fix 15251 PM <
         }
         catch (Exception ex) {
            ex.printStackTrace(Trace.excStream);
         }
      }
      return null;
   }
   //Fine 11723

   //Fix 13110 inizio
   public BigDecimal getVolume()
   {
      return iVolume;
   }

   public void setVolume(BigDecimal volume)
   {
      iVolume = volume;
   }
   //Fix 13110 fine
   //Fix14727 Inizio RA
     public boolean isEm(String tmp){
       return (tmp != null && !tmp.equals("")) ? false :true;
     }
   //Fix14727 Fine RA
   //Fix 14762 inizio
  protected Set getElencoLingue(String where) {
    String sql = "SELECT DISTINCT R_LINGUA FROM " + DocumentoVenditaTM.TABLE_NAME + " WHERE " + where;
    CachedStatement stmt = new CachedStatement(sql);
    Set elencoLingue = new TreeSet();
    if (getStampaInLingua()) {
      ResultSet rs = null;
      try {
        rs = stmt.executeQuery();
        while (rs.next()) {
          String idLingua = rs.getString(1);
          if (idLingua != null)
            elencoLingue.add(idLingua.trim());
          else
            elencoLingue.add(linguaDefault);

        }
      }
      catch (SQLException e) {
        elencoLingue.add(linguaDefault);
        e.printStackTrace(Trace.excStream);
      }
      finally {
        try {
          if (rs != null)
            rs.close();
          stmt.free();
        }
        catch (SQLException e) {
          e.printStackTrace(Trace.excStream);
        }
      }
    }
    else
      elencoLingue.add(linguaDefault);
    return elencoLingue;

  }
//Fix 14762 fine

  //Fix 14931 inizio
  public boolean isRicalcoloPesi()
  {
     return iRicalcoloPesi;
  }

  public void setRicalcoloPesi(boolean ricalcoloPesi)
  {
     iRicalcoloPesi = ricalcoloPesi;
  }

  protected void gestionePesoLordo(boolean stampaSingola)
  {
     if(!stampaSingola)
        return;

     CalcolatorePesiVolume calc = CalcolatorePesiVolume.getInstance();
     BigDecimal pesoLordoCalcolato = calc.getPesoLordoBolla(getPesoNetto(), getPesoLordo(), getNumeroColli(), isRicalcoloPesi());
     setPesoLordo(pesoLordoCalcolato);
  }
  //Fix 14931 fine

  //Fix 18448 - inizio
  /**
   * Aggiunge eventuali ulteriori filtri specifici per personalizzazioni
   * @param condiz Condizioni filtro standard
   */
  protected void riempiCondizioniFiltroPers(Vector condiz) {

  }

  /**
   * Aggiunge eventuali ulteriori condizioni specifiche per personalizzazioni
   * @param whereFiltri Stringa where originaria
   * @return Stringa where modificata
   */
  protected String modificaCondizioniFiltroPers(String whereFiltri) {
    return whereFiltri;
  }

  /**
   * Modifica la stringa sql in base a esigenze di personalizzazione.
   * Tipicamente potrebbe sostituire il nome della tabella da cui attinge i dati
   * @param sql Stringa SQL originaria
   * @return Stringa SQL modificata
   */
  protected String getSQLPers(String sql) {
    return sql;
  }

  /**
   * Modifiche da apportare ad un documento di vendita in fase di stampa per
   * personalizzazioni
   * @param docVen
   */
  protected void modificaDatiDocAzioneStampaPers(DocumentoVendita docVen) {

  }

  /**
   * Effettua qualsiasi azione desiderata nelle personalizzazioni in caso di
   * rilevazione errori
   * @param docVen
   */
  protected void beforeSaveErroriPers(DocumentoVendita docVen) {

  }
  //Fix 18448 - fine

// Fix 19639 inizio
  //Fix 18712 inizio
  public ErrorMessage checkPeriodoFiscaleChiuso(){
    boolean isStampaSingola = getNumeroDocumento() != null && !getNumeroDocumento().equals("") && !getNumeroDocumento().equals("null");
    DocumentoVendita docVen = null;
    if (isStampaSingola)
    {
      try {
        docVen = DocumentoVendita.elementWithKey(getNumeroDocumento(), PersistentObject.NO_LOCK);
      }
      catch (SQLException ex) {
        ex.printStackTrace();
      }
    }
    if((docVen != null) && (docVen.getCollegatoAMagazzino() != StatoAttivita.ESEGUITO)) {
      java.sql.Date dataStampa = getDataStampa();
      PeriodoCalFiscale periodo = CalendarioFiscale.getPeriodoCalFiscaleDaData(dataStampa);
      if (periodo.getStatoChiusuraMag() == PeriodoCalFiscale.DEFINITIVO) {
        return new ErrorMessage("THIP_BS192");
      }
    }
    return null;
  }
  //Fix 18712 fine
	public String iChiaviSelezionati;
	public List iChiaviLavorati = new ArrayList();

	public void impostaMultipleFiltriNumeroDoc(String listaString) {
		Vector colonne = condizioniWhere.getColonneFiltro();
		for (int i = 0; i < colonne.size(); i++) {
			ColonneFiltri colFiltro = (ColonneFiltri) colonne.elementAt(i);
			if (colFiltro.getClassAdName().equals("NumeroDocumento")) {
				CondizioniFiltri.impostaFiltroLista(colFiltro, listaString);
 			}
 		}
	}

	public List getListChiaviSelezionati() {
		List listKeys = new ArrayList();
		String listaKeys = getChiaviSelezionati();
		if(listaKeys == null || listaKeys.equals(""))
			return listKeys;
    java.util.StringTokenizer st = new java.util.StringTokenizer(listaKeys, ColonneFiltri.LISTA_SEP);
    while (st.hasMoreTokens()) {
    	String stt = st.nextToken();
    	listKeys.add(stt);
    }
		return listKeys;
	}

	// L'aggiunto nel log di messagi per i offerte selezionati nella griglia et non lavorati
	public void outputMsgDiDocumentiConErrori(){
		Iterator chiaviSelezionati = (Iterator)getListChiaviSelezionati().iterator();
		while(chiaviSelezionati.hasNext()) {
			String docKey = (String)chiaviSelezionati.next();
			if(!getChiaviLavorati().contains(docKey)) {
				Object[] params = {docKey};
				if(!isDaDDT())//Fix 26807
				    output.println(ResourceLoader.getString("it.thera.thip.base.comuniVenAcq.resources.Documento", "msgSelezionaMultipla", params, lingua));
				else
					output.println(ResourceLoader.getString("it.thera.thip.base.comuniVenAcq.resources.Documento", "msgSelezionaMultiplaDDT", params, lingua));
			}
		}
	}

	public void setChiaviSelezionati(String chiaviSel) {
		iChiaviSelezionati = chiaviSel;
	}

	public String getChiaviSelezionati() {
		return iChiaviSelezionati;
	}

	public void setChiaviLavorati(List chiaviSel) {
		iChiaviLavorati = chiaviSel;
	}

	public List getChiaviLavorati() {
		return iChiaviLavorati;
	}

	public String getKeyDocFormatatto(String key) {
		String azienda = KeyHelper.getTokenObjectKey(key, 1).trim();
		String annoDoc = KeyHelper.getTokenObjectKey(key, 2).trim();
		String numDoc = KeyHelper.getTokenObjectKey(key, 3).trim();		
    		Object[] keyParts = {azienda, annoDoc, numDoc};
    		return KeyHelper.buildObjectKey(keyParts);
	}
	// Fix 19639 fine
	//Fix 23545 inizio
	// mettre questa condizione nella methodo  per  possiamo cambiarlo nella personalizatione.
	public String getcondizioneTipoBolla(){
	 return "AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.TIPO_BOLLA + " = '" + TipoBolla.DDT + "' ";	
	}
	public boolean  controlloValiditaDocPers(){
	 return true;
	}
	//Fix 23545 fine

	// Fix 23548 inizio
	public boolean isStampaSingola(){
	  return getNumeroDocumento() != null && !getNumeroDocumento().equals("") && !getNumeroDocumento().equals("null");
	}
	
	public DocumentoVendita getDocumentoVendita(String numeroDocumento){
	  if (documentoVendita == null){
	    try {
	      documentoVendita =  DocumentoVendita.elementWithKey(numeroDocumento, PersistentObject.NO_LOCK);
	    }
	    catch (SQLException e) {	    
	      e.printStackTrace(Trace.excStream);
	    }
	  }
	  return documentoVendita;
	}
	
	public DocumentoVendita documentoVendita = null;
	
	public ErrorMessage checkIdModSpedizione(){
	  if(getIdModSpedizione() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdModSpedizione(), getIdModSpedizione()) != 0) {
	    if(getModalitaSpedizione() != null && getModalitaSpedizione().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getModalitaSpedizione().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdModConsegna(){
	  if(getIdModConsegna() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdModConsegna(), getIdModConsegna()) != 0) {
	    if(getModalitaConsegna() != null && getModalitaConsegna().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getModalitaConsegna().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdAspettoEsn(){
	  if(getIdAspettoEsn() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdAspettoEsn(), getIdAspettoEsn()) != 0) {
	    if(getAspettoEsteriore() != null && getAspettoEsteriore().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getAspettoEsteriore().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdCauTrasporto(){
	  if(getIdCauTrasporto() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdCauTrasporto(), getIdCauTrasporto()) != 0) {
	    if(getCausaleTrasporto() != null && getCausaleTrasporto().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getCausaleTrasporto().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdVettore1(){
	  if(getIdVettore1() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdVettore1(), getIdVettore1()) != 0) {
	    if(getVettore1() != null && getVettore1().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getVettore1().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdVettore2(){
	  if(getIdVettore2() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdVettore2(), getIdVettore2()) != 0) {
	    if(getVettore2() != null && getVettore2().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getVettore2().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdVettore3(){
	  if(getIdVettore3() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdVettore3(), getIdVettore3()) != 0) {
	    if(getVettore3() != null && getVettore3().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getVettore3().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdSequenzaInd(){
	  if(getIdSequenzaInd() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdSequenzaInd(), getIdSequenzaInd()) != 0) {
	    if(getIndirizzo() != null && getIndirizzo().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getIndirizzo().getKey()));
	    }
	  }
	  return null;
	}
	
	public ErrorMessage checkIdDenAbt(){
	  if(getIdDenAbt() == null) return null;
	  documentoVendita = getDocumentoVendita(getNumeroDocumento());
	  if (isStampaSingola() && documentoVendita != null && Utils.compare(documentoVendita.getIdDenAbt(), getIdDenAbt()) != 0) {
	    if(getClienteDestinatario() != null && getClienteDestinatario().getStato() != DatiComuniEstesi.VALIDO){
	      return new ErrorMessage("THIP40T456", KeyHelper.formatKeyString(getClienteDestinatario().getKey()));
	    }
	  }
	  return null;
	}
	// Fix 23548 fine
  //23645 inizio
  public String getIndirizzoLunga(IndirizzoPrimRose indirizzo){
  	String indirizzoLunga = null;
  	if(indirizzo != null)	{
  		indirizzoLunga = indirizzo.getIndirizzo();
			if(indirizzo.getIndirizzo2() != null){
				indirizzoLunga = indirizzoLunga + " " + indirizzo.getIndirizzo2();
			}
		}
  	return indirizzoLunga;
  }
  //23645 fine
  //Fix 24719 inizio
  protected String generaCondizioneOrderBy(PersDatiVen ptVen, String myOrderBy) {
 	  //Fix 29121  Inizio
	   String orderBy =  generaCondizioneOrderByPerRottura(myOrderBy, ptVen);
	  
	  	if(myOrderBy != null && !myOrderBy.equals("")) //Fix 29121
	 		 myOrderBy = eliminaRidondanzeOrderBy(orderBy, myOrderBy); //Fix 29121 
	  
	    if(myOrderBy != null && !myOrderBy.equals(""))
	        orderBy = orderBy +","+ myOrderBy;
	  
	   //retrun generaCondizioneOrderByPerRottura(myOrderBy, ptVen);//Fix 29121 
	  return orderBy ;
	  //Fix 29121 Fine
  }

  protected String generaCondizioneOrderByPerRottura(String myOrderBy, PersDatiVen ptVen) {
 		
  /*  String orderBy = "DATA_BOLLA,NUMERO_BOLLA,R_CLIENTE,R_DIVISIONE,R_SEQUENZA_IND,R_DEN_ABT,RAGIONE_SOC_DEN,INDIRIZZO_DEN,LOCALITA_DEN," +
    		         "VETTORE1, VETTORE2, VETTORE3 , R_AGGREG_DDT,"; 34452*/
	  //Fix 40943 Inizio
	/*
	 * String orderBy =
	 * "DATA_BOLLA,NUMERO_BOLLA,R_CLIENTE,R_DIVISIONE,R_SEQUENZA_IND,R_DEN_ABT,RAGIONE_SOC_DEN,INDIRIZZO_DEN,LOCALITA_DEN,"
	 * +
	 * "CAP_DEN,R_NAZIONE_DEN,R_PROVINCIA_DEN, VETTORE1, VETTORE2, VETTORE3 , R_AGGREG_DDT,"
	 * ;//Fix 34452
	 */	    
	  
	  String orderBy = "DATA_BOLLA,NUMERO_BOLLA,R_CLIENTE,R_DIVISIONE,R_SEQUENZA_IND,R_DEN_ABT,RAGIONE_SOC_DEN,INDIRIZZO_DEN,LOCALITA_DEN," +
	  		     "CAP_DEN,R_NAZIONE_DEN,R_PROVINCIA_DEN, VETTORE1, VETTORE2, VETTORE3 , R_AGGREG_DDT, SCN_FINALE_FAT, PRC_SCNFIN_FAT,";//Fix 40943
	  //Fix 40943 Fine

    if (ptVen.isAblCauVenDDT())
      orderBy += "R_CAU_DOC_VEN,";

    if (ptVen.isAblAgeDDT())
      orderBy += "R_AGENTE,";

    if (ptVen.isAblModSpeDDT())
      orderBy += "R_MOD_SPEDIZIONE,";

    if (ptVen.isAblModCngDDT())
      orderBy += "R_MOD_CONSEGNA,";

    if (ptVen.isAblSpeBolDDT())
      orderBy += "ADB_SPS_INCASSO,";

    if (ptVen.isAblSpeBolDDT())
      orderBy += "ADB_SPS_BO_NO_IVA,";

    if (ptVen.isAblCommesseDDT())
      orderBy += "R_COMMESSA,";

    if (ptVen.isAblCigCupDDT())
      orderBy += "CODICE_CIG,CODICE_CUP,";

    if (ptVen.isAblLineaCreditoDDT())
      orderBy += "ID_LINEA_CREDITO,";

    if (ptVen.isAblGiroConsegneDDT())
      orderBy += "R_GIRO_CONSEGNE,";

  //Fix 40413 Inizio
  	 if (ptVen.isAblCauContabileDDT())
  	  orderBy += "R_CAU_CONTABILE,";
  		//Fix 40413 Fine
    
    if (ptVen.isAblSchedaTraportoDDT()){
    	 orderBy += "COMMITTENTE,DES_COMMITTENTE,CARICATORE,DES_CARICATORE,PROPRIETARIO,DES_PROPRIETARIO,DICHIARAZIONI,R_TIPO_MERCE,DESCR_MERCE,LUOGO_CARICO," +
	                "LUOGO_SCARICO,OSSERVAZIONI,ISTRUZIONI,LUOGO_COMPILAZIONE,DATA_COMPILAZIONE,COMPILATORE,";
    }

    orderBy += "RAGGRUPPA_DDT";
    /*
    if(myOrderBy != null && !myOrderBy.equals(""))
      orderBy = orderBy +","+ myOrderBy;
	*/
    return orderBy;
  }
  //Fix 29121 inizio
  protected String eliminaRidondanzeOrderBy(String orderBy, String myOrderBy) { 
		List retList = new ArrayList();
  	List orderByList = getOrderByList(myOrderBy);
  	if(orderByList.isEmpty())
  		return "";
  	
  	Iterator it = orderByList.iterator();
  	while(it.hasNext()) {
  		String criteria = (String)it.next();
  		String nomeColonna = criteria.substring(criteria.lastIndexOf(".")+1);
  		int posSpa = nomeColonna.indexOf(" ");
  		if (posSpa>0)
  			nomeColonna = nomeColonna.substring(0,posSpa);
  		if(!colonnaOrdinamentoEsisteGia(nomeColonna, orderBy)) {
  			retList.add(criteria);
  		}
  	}
  	return concatOrderByString(retList);
  }
  
  protected List getOrderByList(String orderBy) {
  	List list = new ArrayList();
  	while (orderBy.indexOf(",") > 0) {
  		String a = orderBy.substring(0, orderBy.indexOf(","));
  		list.add(a.trim());
  		orderBy = orderBy.substring(orderBy.indexOf(",")+1, orderBy.length());
  	}
  	if(!orderBy.trim().equals(""))
  		list.add(orderBy.trim());
  	return list;
  }
  
  protected boolean colonnaOrdinamentoEsisteGia(String nomeColonna, String orderBy) {
  	Iterator listProposizioni = generaListProposizioni(nomeColonna).iterator();
  	while(listProposizioni.hasNext()) {
  		String prop = (String)listProposizioni.next();
  		if(orderBy.indexOf(prop) > 0)
  			return true;
  	}
  	return false;
  }
  
  protected List generaListProposizioni(String colonna) {
  	List prop = new ArrayList();
  	prop.add("." + colonna + ",");
  	prop.add("." + colonna + " ");  	
  	prop.add(" " + colonna + ",");  	
  	prop.add(" " + colonna + " ");  	
  	prop.add("," + colonna + ",");  	
  	prop.add("," + colonna + " ");
  	return prop;
  }  
	
  protected String concatOrderByString(List retList) {
  	String retOrderBy = "";
  	boolean isFirst = true;
  	Iterator retListIt = retList.iterator();
  	while(retListIt.hasNext()) {
  		String ord = (String)retListIt.next();
  		if(!isFirst)
  			retOrderBy = retOrderBy + ", "; 
  		retOrderBy = retOrderBy.concat(ord);
  		isFirst = false;
  	}
  	return retOrderBy;
  }
  //Fix 29121 fine


  protected List raggruppaDocumenti(String where, String myOrderBy) {
    List docsRaggruppaList = new ArrayList();
    List docsRaggruppa = new ArrayList();
    PersDatiVen ptVen = PersDatiVen.getCurrentPersDatiVen();
    char azioneStampa = getAzione();
    int numMaxRighe = ptVen.getNumMaxRigheAccorpDDT();
    if (azioneStampa != DatiGeneraliFattura.AZIONE_STAMPA && azioneStampa != DatiGeneraliFattura.AZIONE_PRESTAMPA)
      numMaxRighe = 0;
    PersistentObjectCursor pCursor = null;//40762
    try {
      DocumentoVendita precObj = null;
      int numRigheDDTCorrente = 0;
      
      //where = Utils.replace(where, SystemParam.getSchema("THIP")+"DOC_VEN_TES" , DOCVEN_SDT_VIEW_NAME); //Fix 29803
      where = Utils.replace(where, DocumentoVenditaTM.TABLE_NAME , DOCVEN_SDT_VIEW_NAME);//Fix 29803       
      //myOrderBy = Utils.replace(myOrderBy, SystemParam.getSchema("THIP")+"DOC_VEN_TES" , DOCVEN_SDT_VIEW_NAME); //Fix 29803
      myOrderBy = Utils.replace(myOrderBy, DocumentoVenditaTM.TABLE_NAME , DOCVEN_SDT_VIEW_NAME); //Fix 29803
      
	  String keysSelectStatement = "SELECT " + DocumentoVenditaTM.ID_AZIENDA + "," + DocumentoVenditaTM.ID_ANNO_DOC +","+DocumentoVenditaTM.ID_NUMERO_DOC +
    		                       " FROM "+ DOCVEN_SDT_VIEW_NAME +
    		                       " WHERE " + where + " ORDER BY " + myOrderBy;
      
      output.println();//Fix 28196
      output.println(keysSelectStatement);//Fix 28196
      
      pCursor = new PersistentObjectCursor(DocumentoVendita.class.getName(), keysSelectStatement, PersistentObject.OPTIMISTIC_LOCK);
      while (pCursor.hasNext()) {
        boolean rompo = false;
        int numRigheDoc = 0;
        DocumentoVendita currObj = (DocumentoVendita)pCursor.next();

        if (precObj == null) {
          docsRaggruppa.add(currObj.getKey());
        }
        else {
            if (numMaxRighe > 0) {
                // determina numero di righe primarie del documento
                numRigheDoc = getNumeroRigheDocumento(currObj.getIdAzienda(), currObj.getIdAnnoDoc(), currObj.getIdNumeroDoc());
                if (numRigheDDTCorrente + numRigheDoc > numMaxRighe)
                  rompo = true;
              }

            if (!rompo){
              if (!eseguiConfronto(precObj, currObj, ptVen))
                rompo = true;
              else
                docsRaggruppa.add(currObj.getKey());
            }
        }
        if (rompo) {
          docsRaggruppaList.add(new ArrayList(docsRaggruppa));
          docsRaggruppa.clear();
          docsRaggruppa.add(currObj.getKey());
          numRigheDDTCorrente = 0;
        }

        precObj = currObj;
        if (numMaxRighe > 0)
          numRigheDDTCorrente += numRigheDoc;
      }
      docsRaggruppaList.add(new ArrayList(docsRaggruppa));
      docsRaggruppa.clear();
      //pCursor.close();//40762
    }
    catch (SQLException ex) {
      ex.printStackTrace();
    }
    catch (Exception ex) {
     ex.printStackTrace();
    }
	//40762 inizio
    finally {
		if(pCursor != null)
			try{pCursor.free();}catch(SQLException e) {e.printStackTrace(Trace.excStream);}
	}
    //40762 fine
    return docsRaggruppaList;
  }

  protected boolean eseguiConfronto(DocumentoVendita precObj, DocumentoVendita currObj, PersDatiVen ptVen) throws Exception {
    boolean isOk = true;
    
    //Fix 31477 Inizio
    if (ptVen.isRitenutaAccontoDDT() && (precObj.hasRitenutaAcconto() || currObj.hasRitenutaAcconto()))
   	 return false;
    //Fix 31477 Fine
    
    isOk = test(precObj.getIdNumBolle(), currObj.getIdNumBolle(), true) &&
           test(precObj.getIdSerieNumBolle(), currObj.getIdSerieNumBolle(), true) &&
           test(precObj.getNumeroBolla(), currObj.getNumeroBolla(), true) &&
           test(precObj.getDataBolla(), currObj.getDataBolla(), true) &&
           test(precObj.getClienteFatturazione(),currObj.getClienteFatturazione(), ptVen.isAblCliFatturazioneDDT()) &&
           test(precObj.getIdCliente(), currObj.getIdCliente(), true) &&
           testDestinazione(precObj, currObj) &&
           test(precObj.getDivisione(), currObj.getDivisione(), true) &&
           test(precObj.getIdVettore1(), currObj.getIdVettore1(), true) &&
           test(precObj.getIdVettore2(), currObj.getIdVettore2(), true) &&
           test(precObj.getIdVettore3(), currObj.getIdVettore3(), true) &&
           test(precObj.getIdAggregazioneDDT(), currObj.getIdAggregazioneDDT(), true) &&
           test(precObj.getIdCau(), currObj.getIdCau(), ptVen.isAblCauVenDDT()) &&
           test(precObj.getCategoriaContabile(), currObj.getCategoriaContabile(),ptVen.isAblCatContCliDDT()) &&
           testCausaliContabili(precObj, currObj, ptVen) &&
           test(precObj.getIdLineaCredito(), currObj.getIdLineaCredito(), ptVen.isAblLineaCreditoDDT()) &&
           test(precObj.getIdCommessa(), currObj.getIdCommessa(), ptVen.isAblCommesseDDT()) &&
           testCigCup(precObj, currObj, ptVen.isAblCigCupDDT()) &&
           //testBoolean(precObj.isFatturaPA(), currObj.isFatturaPA(), ptVen.isAblFatturaPADDT()) &&//Fix 27148
           test(precObj.getFatturaPA()+"", currObj.getFatturaPA()+"", ptVen.isAblFatturaPADDT()) &&//Fix 27148
           testBoolean(precObj.isSplitPayment(), currObj.isSplitPayment(), ptVen.isAblSplitPaymentDDT()) &&
           testCampiPerFattPA(precObj.getDestinatarioFatturaPA(), currObj.getDestinatarioFatturaPA(), precObj.getFatturaPA(),ptVen.isAblDestinatarioFattPADDT()) &&
           testCampiPerFattPA(precObj.getRiferimAmministrazione(), currObj.getRiferimAmministrazione(), precObj.getFatturaPA(),ptVen.isAblRifAmministrazioneDDT()) &&
           test(precObj.getPecDestinatario(), currObj.getPecDestinatario(), ptVen.isAblFatturaPADDT()) &&//Fix 27148
           test(precObj.getValuta(), currObj.getValuta(), ptVen.isAblValutaDDT()) &&
           test(precObj.getAssoggettamentoIVA(), currObj.getAssoggettamentoIVA(), ptVen.isAblAssoggIvaDDT()) &&
           test(precObj.getAgente(), currObj.getAgente(), ptVen.isAblAgeDDT()) &&
           test(precObj.getModalitaPagamento(), currObj.getModalitaPagamento(), ptVen.isAblModPagamentoDDT()) &&
           test(precObj.getDataInizioPagamento(), currObj.getDataInizioPagamento(), ptVen.isAblDataInizioPagDDT()) &&
           test(precObj.getPrcScontoFineFattura(), currObj.getPrcScontoFineFattura(), ptVen.isAblScontoFineFattDDT()) &&
           test(precObj.getModalitaSpedizione(), currObj.getModalitaSpedizione(), ptVen.isAblModSpeDDT()) &&
           test(precObj.getModalitaConsegna(), currObj.getModalitaConsegna(), ptVen.isAblModCngDDT()) &&
           test(precObj.getIdGiroConsegne(), currObj.getIdGiroConsegne(), ptVen.isAblGiroConsegneDDT()) &&
           testSchedaDiTrasporto(precObj.getSchedaDiTrasporto(), currObj.getSchedaDiTrasporto(), ptVen.isAblSchedaTraportoDDT()) &&
           ((!ptVen.isAblSpeIncDDT()) || precObj.getAdbSpeseIncasso() == currObj.getAdbSpeseIncasso()) &&
           ((!ptVen.isAblSpeBolDDT()) || precObj.getAdbSpeseBolloFatSenzaIVA() == currObj.getAdbSpeseBolloFatSenzaIVA()) &&
           (currObj.getRaggruppamentoDDT() && precObj.getRaggruppamentoDDT() == currObj.getRaggruppamentoDDT())  &&    	        
	        test(precObj.getScontoFinaleFat(), currObj.getScontoFinaleFat(), true) &&  //33195
	        test(precObj.getPercScontoFinaleFat(), currObj.getPercScontoFinaleFat(), true); //33195;;
    return isOk;
  }
  
  protected boolean testSchedaDiTrasporto(SchedaDiTrasporto obj1, SchedaDiTrasporto obj2, boolean rompi) {
	    if (!rompi)
	      return true;
	    
	    boolean ret = false;
	    if (obj1 != null) {
	      if (obj2 != null) {
	    	  ret = ((Utils.compare(obj1.getCommittente(), obj2.getCommittente()) == 0)    &&
	    			equalsString(obj1.getDesCommittente(),obj2.getDesCommittente())       &&
	    			(Utils.compare(obj1.getCaricatore(), obj2.getCaricatore()) == 0)      &&
	    			equalsString(obj1.getDesCaricatore(),obj2.getDesCaricatore())         &&
	    			(Utils.compare(obj1.getProprietario(), obj2.getProprietario()) == 0)  && 
	    			equalsString(obj1.getDesProprietario(),obj2.getDesProprietario())     &&
	    			equalsString(obj1.getDichiarazioni(),obj2.getDichiarazioni())         &&
	    			equalsString(obj1.getRTipoMerce(),obj2.getRTipoMerce())               &&
	    			equalsString(obj1.getDescrMerce(),obj2.getDescrMerce())               &&
	    			equalsString(obj1.getLuogoCarico(),obj2.getLuogoCarico())             &&
	    			equalsString(obj1.getLuogoScarico(),obj2.getLuogoScarico())           &&
	    			equalsString(obj1.getOsservazioni(),obj2.getOsservazioni())           &&
	    			equalsString(obj1.getIstruzioni(),obj2.getIstruzioni())               &&
	    			equalsString(obj1.getLuogoCompilazione(),obj2.getLuogoCompilazione()) &&
	    			test(obj1.getDataCompilazione(),obj2.getDataCompilazione(),true)      &&
	    			equalsString(obj1.getCompilatore(),obj2.getCompilatore()));
	      }
	    }
	    else {
	      if (obj2 == null)
	        ret = true;
	    }
	    return ret;
  }

  protected boolean testBoolean(boolean boolean1, boolean boolean2, boolean rompi) {
    if (!rompi)
      return true;
    if (boolean1 != boolean2)
      return false;
    return true;
  }

  protected boolean testCigCup(DocumentoVendita obj1, DocumentoVendita obj2, boolean abilita) throws Exception {
	    if (!abilita)
	      return true;
	    
	    //Fix 28691 inizio
	    //String CIG1 = obj1.getCommessa().getCodiceCIG();
	    //String CIG2 = obj2.getCommessa().getCodiceCIG();
	    //String CUP1 = obj1.getCommessa().getCodiceCUP();
	    //String CUP2 = obj2.getCommessa().getCodiceCUP();
	    String CIG1 = null;
	    String CIG2 = null;
	    String CUP1 = null;
	    String CUP2 = null;
 
	    if(obj1.getCommessa() != null) {
	    	CIG1 = obj1.getCommessa().getCodiceCIG();
	    	CUP1 = obj1.getCommessa().getCodiceCUP();
	    }

	    if(obj2.getCommessa() != null) {
	    	CIG2 = obj2.getCommessa().getCodiceCIG();
	    	CUP2 = obj2.getCommessa().getCodiceCUP();
	    }
	    //Fix 28691 fine
	    if (!equalsString(CIG1, CIG2) || !equalsString(CUP1, CUP2))
	      return false;
	    return true;
	  }

  public boolean equalsString(String s1, String s2) {
    if (s1 == null && s2 == null)
      return true;
    if (s1 == null || s2 == null)
      return false;
    return s1.equals(s2);
  }

  protected boolean testCausaliContabili(DocumentoVendita obj1, DocumentoVendita obj2, PersDatiVen pt) throws Exception {
    if(!pt.isAblCauContabileDDT())
      return true;
    //40413 Inizio
    /*
    CausaleDocumentoVendita cau1 = CausaleDocumentoVendita.elementWithKey(pt.getIdAzienda() + PersistentObject.KEY_SEPARATOR + obj1.getIdCau(), PersistentObject.NO_LOCK);
    CausaleDocumentoVendita cau2 = CausaleDocumentoVendita.elementWithKey(pt.getIdAzienda() + PersistentObject.KEY_SEPARATOR + obj2.getIdCau(), PersistentObject.NO_LOCK);
    if (cau1 != null && cau2 != null) {
      CausaleContabile causCont1 = cau1.getCausaleContabile(obj1.getCategoriaContabile());
      CausaleContabile causCont2 = cau2.getCausaleContabile(obj2.getCategoriaContabile());
      if (causCont1 != null && causCont2 != null) {
        if (causCont1.getIdCauContabile().equals(causCont2.getIdCauContabile())) {
          return true;
        }
      }
      else if (causCont1 == null && causCont2 == null)
        return true;
    }
    return false;
    */
    
    String causCont1 = obj1.recuperaIdCausaleContabile();
    String causCont2 = obj2.recuperaIdCausaleContabile();
    return Utils.areEqual(causCont1, causCont2);
    //Fix 40413 Fine    
  }

  protected boolean testDestinazione(DocumentoVendita obj1, DocumentoVendita obj2) {
    String idDenAbt1 = obj1.getIdDenAbt();
    String idDenAbt2 = obj2.getIdDenAbt();
    if (idDenAbt1 != null && idDenAbt2 != null && idDenAbt1.equals(idDenAbt2))
      return true;
        //34452 inizio
    if (idDenAbt1 != null && idDenAbt2 != null && !idDenAbt1.equals(idDenAbt2))
        return false;
    
    if ((idDenAbt1 == null && idDenAbt2 != null) || (idDenAbt1 != null && idDenAbt2 == null))
    	return false;
    //34452 Fine

   // if (idDenAbt1 == null && idDenAbt2 == null) {34452
      BigDecimal seqInd1 = obj1.getIdSequenzaInd();
      BigDecimal seqInd2 = obj2.getIdSequenzaInd();
      if (seqInd1 != null && seqInd2 != null && seqInd1.compareTo(seqInd2) == 0)
        return true;
    
     //34452 inizio
      if (seqInd1 != null && seqInd2 != null && !seqInd1.equals(seqInd2))
          return false;
      
      if ( (seqInd1 == null && seqInd2 != null)  || (seqInd1 != null && seqInd2 == null))
    	  return false;
      //34452 Fine
      
     // if (seqInd1 == null && seqInd2 == null) {34452
        String ragSoc1 = obj1.getRagioneSocaleDest();
        String ragSoc2 = obj2.getRagioneSocaleDest();
        String indirizzo1 = obj1.getIndirizzoDestinatario();
        String indirizzo2 = obj2.getIndirizzoDestinatario();
        // 34452 inizio
        String localitaDes1 = obj1.getLocalitaDestinatario();
        String localitaDes2 = obj2.getLocalitaDestinatario();
        String capDes1 = obj1.getCAPDestinatario();
        String capDes2 = obj2.getCAPDestinatario();
        String nazioneDes1 = obj1.getIdNazioneDen();
        String nazioneDes2 = obj2.getIdNazioneDen();
        String provinciaDes1 = obj1.getIdProvinciaDen();
        String provinciaDes2 = obj2.getIdProvinciaDen();
        
        boolean equalsRagSoc = Utils.areEqual(ragSoc1, ragSoc2);
        boolean equalsRagInd = Utils.areEqual(indirizzo1, indirizzo2);
        boolean equalsLocalita = Utils.areEqual(localitaDes1, localitaDes2);
        boolean equalsCap = Utils.areEqual(capDes1, capDes2);
        boolean equalsNazione = Utils.areEqual(nazioneDes1, nazioneDes2);
        boolean equalsProvincia = Utils.areEqual(provinciaDes1, provinciaDes2);
        
        return  (equalsRagSoc && equalsRagInd && equalsLocalita && equalsCap && equalsNazione && equalsProvincia);
       
        /*if (ragSoc1 == null && ragSoc2 == null) {
          if (indirizzo1 == null && indirizzo2 == null)
            return true;
            
        }*/
    //  }
   // }
   // return false;
  // Fix 34452 Fine
  }

  //protected boolean testCampiPerFattPA(Object obj1, Object obj2, boolean isFatturaPA, boolean rompi) {//Fix 27148
  protected boolean testCampiPerFattPA(Object obj1, Object obj2, char typoFattElett, boolean rompi) {//Fix 27148
    //if(!isFatturaPA)//Fix 27148
	if(typoFattElett == CausaleDocumentoVendita.TIPO_FATELETT_ALTRO)//Fix 27148
      return true;
    return test(obj1,obj2,rompi);
  }

  protected boolean test(Object obj1, Object obj2, boolean rompi) {
    if (!rompi)
      return true;
    boolean ret = false;
    if (obj1 != null) {
      if (obj2 != null && obj1.equals(obj2)) {
        ret = true;
      }
    }
    else {
      if (obj2 == null)
        ret = true;
    }
    return ret;
  }

  protected static CachedStatement selectRigheDoc = new CachedStatement(
    "SELECT COUNT(*) FROM " + DocumentoVenditaRigaTM.TABLE_NAME_PRINCIPALE +
    " WHERE " + DocumentoVenditaRigaTM.ID_AZIENDA + " = ?" +
    " AND " + DocumentoVenditaRigaTM.ID_ANNO_DOC + " = ? " +
    " AND " + DocumentoVenditaRigaTM.ID_NUMERO_DOC + " = ? " +
    " AND " + DocumentoVenditaRigaTM.ID_DET_RIGA_DOC + " = 0"
    );

  protected static synchronized int getNumeroRigheDocumento(String idAzienda, String idAnnoDoc, String idNumeroDoc) {
    int nRows = 0;
    try {
      PreparedStatement stmtSelect = selectRigheDoc.getStatement();

      Database db = ConnectionManager.getCurrentDatabase();
      db.setString(stmtSelect, 1, idAzienda);
      db.setString(stmtSelect, 2, idAnnoDoc);
      db.setString(stmtSelect, 3, idNumeroDoc);

      ResultSet rs = stmtSelect.executeQuery();
      while (rs.next()) {
        nRows = rs.getInt(1);
      }
    }
    catch (SQLException e) {
      e.printStackTrace();
    }
    return nRows;
  }

  //28188 inizio
  protected static synchronized int getNumeroRigheDocumento(String idAzienda, String idAnnoDoc, String idNumeroDoc, char tpBene) {
    if((!PersDatiVen.getCurrentPersDatiVen().isGestBeniDeteriorabili() || tpBene == DocumentoVenditaRiga.TIPO_BENE_DEP_NON_GESTITO))
    	return getNumeroRigheDocumento(idAzienda, idAnnoDoc, idNumeroDoc);
  	
    String request = "SELECT COUNT(*) FROM " + DocumentoVenditaRigaTM.TABLE_NAME_PRINCIPALE +
  			" WHERE " + DocumentoVenditaRigaTM.ID_AZIENDA + " = ?" +
  			" AND " + DocumentoVenditaRigaTM.ID_ANNO_DOC + " = ? " +
  			" AND " + DocumentoVenditaRigaTM.ID_NUMERO_DOC + " = ? " +
  			" AND " + DocumentoVenditaRigaTM.ID_DET_RIGA_DOC + " = 0" + 
  			" AND (" + DocumentoVenditaRigaTM.TIPO_BENE_DEP + " IN ( '" + tpBene + "', '" + DocumentoVenditaRiga.TIPO_BENE_DEP_PER_SPESA + "' ))";      
  	
  	CachedStatement selectRigheDoc = new CachedStatement(request);
  	int nRows = 0;
      try {
        PreparedStatement stmtSelect = selectRigheDoc.getStatement();

        Database db = ConnectionManager.getCurrentDatabase();
        db.setString(stmtSelect, 1, idAzienda);
        db.setString(stmtSelect, 2, idAnnoDoc);
        db.setString(stmtSelect, 3, idNumeroDoc);
        
        ResultSet rs = stmtSelect.executeQuery();
        while (rs.next()) {
          nRows = rs.getInt(1);
        }
      }
      catch (SQLException e) {
        e.printStackTrace();
      }
      return nRows;
    }
  
  //28188 fine
  protected void riempiNumeratoreBolla() {
    iNumeratoreBolla = (NumeratoreHandler) Factory.createObject(NumeratoreHandler.class); ;
    iNumeratoreBolla.setOwner(docVenTes);
    iNumeratoreBolla.setNumeratore(docVenTes.getNumeratoreBolla());
    iNumeratoreBolla.setIdAzienda(docVenTes.getIdAzienda());
    iNumeratoreBolla.setIdNumeratore(docVenTes.getIdNumBolle());
    iNumeratoreBolla.setIdSerie(docVenTes.getIdSerieNumBolle());
    if (docVenTes.getIdSottoSerieBolla() != null && !docVenTes.getIdSottoSerieBolla().trim().equals(""))
      iNumeratoreBolla.setIdSottoserie(docVenTes.getIdSottoSerieBolla());
  }

  protected void impostaDatiTrasporto(DocumentoVendita docVenTes) {
    if (docVenTes.getNumeroColli() != 0)
      testataBolla.setNumeroColli(testataBolla.getNumeroColli() + docVenTes.getNumeroColli());
    else
      testataBolla.setNumeroColli(testataBolla.getNumeroColli() + getNumeroColli());

    if (testataBolla.getPesoLordo() == null) testataBolla.setPesoLordo(new BigDecimal("0"));
    if (docVenTes.getPesoLordo() != null)
      testataBolla.setPesoLordo(testataBolla.getPesoLordo().add(docVenTes.getPesoLordo()));
    else
      if(getPesoLordo() != null)	
         testataBolla.setPesoLordo(testataBolla.getPesoLordo().add(getPesoLordo()));

    if (testataBolla.getPesoNetto() == null) testataBolla.setPesoNetto(new BigDecimal("0"));
    if (docVenTes.getPesoNetto() != null)
      testataBolla.setPesoNetto(testataBolla.getPesoNetto().add(docVenTes.getPesoNetto()));
    else
      if(getPesoNetto() != null)	
         testataBolla.setPesoNetto(testataBolla.getPesoNetto().add(getPesoNetto()));

    if (testataBolla.getVolume() == null) testataBolla.setVolume(new BigDecimal("0"));
    if (docVenTes.getVolume() != null)
      testataBolla.setVolume(testataBolla.getVolume().add(docVenTes.getVolume()));
    else
      if(getVolume() != null)	
         testataBolla.setVolume(testataBolla.getVolume().add(getVolume()));
  }

  protected List getDocsARegredireList(DocumentoVendita docVenTes) {
    List docsARegredire = testataBolla.getDocsAccList();
    if(!docsARegredire.contains(docVenTes))
      docsARegredire.add(docVenTes);
    return docsARegredire;
  }

  protected List gestioneDocsRaggDDT(PersDatiVen ptVen, List docsRaggruppaList,List keysDoc) {
    List docsRaggruppaNewList = new ArrayList();
    if(ptVen.isAccorpamentoDDT() && !isStampaSingola){
      Iterator iter = docsRaggruppaList.iterator();
      while(iter.hasNext()){
        List l = (List)iter.next();
        l = gestioneDocsAccorpNotSingola(l);
        docsRaggruppaNewList.add(l);
      }
      return docsRaggruppaNewList;
    }
    else{
      if(!ptVen.isAccorpamentoDDT())
        return keysDoc;
      docsRaggruppaNewList = gestioneDocsAccorpSingola(keysDoc);
      if(docsRaggruppaNewList.size()> keysDoc.size()){
        isStampaSingola = false;
        return docsRaggruppaNewList;
      }
      else
        return keysDoc;
    }
  }

  protected List gestioneDocsAccorpSingola(List keysDoc) {
    List docsRaggruppaNewList = new ArrayList();
    String keyDoc = (String)keysDoc.get(0);
    DocumentoVendita docVenTes = (DocumentoVendita) Factory.createObject(DocumentoVendita.class);
    docVenTes.setKey(keyDoc);
    boolean isOk = false;
    try {
      isOk = docVenTes.retrieve();
      if (isOk) {
        //List docsRaggConDatiBolle = getDocsRaggConDatiBolle(docVenTes.getIdAzienda(),docVenTes.getDataBolla(), docVenTes.getNumeroBolla()); //28511
        List docsRaggConDatiBolle = getDocsRaggConDatiBolle(docVenTes.getIdAzienda(),docVenTes.getDataBolla(), docVenTes.getNumeroBolla(), docVenTes.getTipoBolla());   //28511
        docsRaggruppaNewList.addAll(docsRaggConDatiBolle);
      }
    }
    catch (SQLException ex) {
      ex.printStackTrace();
    }
    return docsRaggruppaNewList;
  }

  protected List gestioneDocsAccorpNotSingola(List docsRaggruppaList) {
    List docsRaggruppaNewList = new ArrayList();
    Iterator iter = docsRaggruppaList.iterator();
    while (iter.hasNext()) {
      String keyDoc = (String) iter.next();
      DocumentoVendita docVenTes = (DocumentoVendita) Factory.createObject(DocumentoVendita.class);
      docVenTes.setKey(keyDoc);
      boolean isOk = false;
      try {
        isOk = docVenTes.retrieve();
        if (isOk) {
          //List docsRaggConDatiBolle = getDocsRaggConDatiBolle(docVenTes.getIdAzienda(),docVenTes.getDataBolla(), docVenTes.getNumeroBolla()); //28511
          List docsRaggConDatiBolle = getDocsRaggConDatiBolle(docVenTes.getIdAzienda(),docVenTes.getDataBolla(), docVenTes.getNumeroBolla(), docVenTes.getTipoBolla()); //28511
          Iterator i = docsRaggConDatiBolle.iterator();
          while(i.hasNext()){
            String docKey = (String)i.next();
            if(!docsRaggruppaNewList.contains(docKey))
              docsRaggruppaNewList.add(docKey);
          }
        }
      }
      catch (SQLException ex) {
        ex.printStackTrace();
      }
    }
    return docsRaggruppaNewList;
  }

  protected static final String selectDocsVen = "SELECT " + DocumentoVenditaTM.ID_ANNO_DOC + ", "
                                                    + DocumentoVenditaTM.ID_NUMERO_DOC
                                                    + " FROM " + DocumentoVenditaTM.TABLE_NAME + " WHERE "
                                                    + DocumentoVenditaTM.ID_AZIENDA + " =? AND "
                                                    + DocumentoVenditaTM.DATA_BOLLA + " =? AND "
                                                    + DocumentoVenditaTM.NUMERO_BOLLA + " =? AND "
                                                    + DocumentoVenditaTM.TIPO_BOLLA + " =? "; //28511

  public static CachedStatement selectDocsVenCS = new CachedStatement(selectDocsVen);

  //28511 inizio
  /**
   * @deprecated
   */
  public synchronized static List getDocsRaggConDatiBolle(String idAzienda,java.sql.Date dataBolla, String numeroBolla) {
  	return getDocsRaggConDatiBolle(idAzienda, dataBolla, numeroBolla, TipoBolla.DDT); 
  }
  
  //public synchronized static List getDocsRaggConDatiBolle(String idAzienda,java.sql.Date dataBolla, String numeroBolla) {
  public synchronized static List getDocsRaggConDatiBolle(String idAzienda,java.sql.Date dataBolla, String numeroBolla, char tpBolla) {  	
  //28511 fine

    List docsRaggNewList = new ArrayList();
    ResultSet rs = null;
    try {
      PreparedStatement ps = selectDocsVenCS.getStatement();
      Database db = ConnectionManager.getCurrentDatabase();
      db.setString(ps, 1, idAzienda);
      ps.setDate(2, dataBolla);
      db.setString(ps, 3, numeroBolla);
      db.setString(ps, 4, tpBolla+""); //28511  
      rs = selectDocsVenCS.executeQuery();
      while (rs.next()) {
        String annoDoc = rs.getString(1);
        String numDoc = rs.getString(2);
        if (annoDoc != null && !annoDoc.equals("") && numDoc != null && !numDoc.equals("")) {
          //Fix 34981 String docKey = KeyHelper.buildObjectKey(new String[] {idAzienda, annoDoc, numDoc});
        	String docKey = KeyHelper.buildObjectKey(new String[] {idAzienda, annoDoc.trim(), numDoc});//Fix 34981
        	docsRaggNewList.add(docKey);
        }
      }
    }
    catch (SQLException e) {
      e.printStackTrace(Trace.excStream);
    }
    finally {
      try {
        if (rs != null)
          rs.close();
      }
      catch (SQLException e) {
        e.printStackTrace(Trace.excStream);
      }
    }
    return docsRaggNewList;
  }

  protected void riempiDDTTestata(ReportDdtBollaTestata testataBolla,DocumentoVendita docVenTes) {
	if(getAzione() == ReportDdtBollaTestata.PRESTAMPA)
	    return;  
    if(testataBolla != null){
      if(isPrimaDoc){
        ddtTestata = (DdtTes) Factory.createObject(DdtTes.class);		
        ddtTestata.setIdAzienda(Azienda.getAziendaCorrente());
        ddtTestata.setIdAnnoDdt(testataBolla.getIdAnnoDoc());
        ddtTestata.setIdNumeroDdt(testataBolla.getIdNumeroDoc());
        ddtTestata.setTipoDdt(new Character(DdtTes.TIPO_DDT_VEN));		
        ddtTestata.setDataDdt(testataBolla.getDataDoc());
        ddtTestata.setNumeroDdtFmt(testataBolla.getNumeroDocFmt());
        ddtTestata.setIdAnagrafico(testataBolla.getRAnagrafico());
        ddtTestata.setIdCliente(testataBolla.getCodClifor());
        ddtTestata.setIdAggregDdt(docVenTes.getIdAggregazioneDDT()); 
        ddtTestata.setIdSequenzaInd(testataBolla.getRSequenzaInd());
        ddtTestata.setIdDenAbt(testataBolla.getRDenAbt());
        ddtTestata.setRagioneSocDen(testataBolla.getRagioneSocDen());
        ddtTestata.setIndirizzoDen(testataBolla.getIndirizzoDen());
        ddtTestata.setLocalitaDen(testataBolla.getLocalitaDen());
        ddtTestata.setCapDen(testataBolla.getCapDen());
        ddtTestata.setIdNazioneDen(testataBolla.getRNazioneDen());
        ddtTestata.setDesNazioneDen(testataBolla.getDesNazioneDen());
        ddtTestata.setIdProvinciaDen(testataBolla.getRProvinciaDen());
        ddtTestata.setIdModPagamento(testataBolla.getRModPagamento());
        ddtTestata.setIdModSpedizione(testataBolla.getRModSpedizione());
        ddtTestata.setDesModSpediz(testataBolla.getDesModSpediz());
        ddtTestata.setIdModConsegna(testataBolla.getRModConsegna());
        ddtTestata.setDesModConsegna(testataBolla.getDesModConsegna());
        ddtTestata.setIdAspettoEsn(testataBolla.getRAspettoEsn());
        ddtTestata.setDesAspettoEsn(testataBolla.getDesAspettoEsn());
        ddtTestata.setIdCauTrasporto(docVenTes.getIdCauTrasporto());
        ddtTestata.setDesCauTrasporto(docVenTes.getDescrCausaleTrasporto());
        ddtTestata.setTargaMezzo(testataBolla.getTargaMezzo());
        ddtTestata.setIdVettore1(testataBolla.getVettore1());
        ddtTestata.setIdVettore2(testataBolla.getVettore2());
        ddtTestata.setIdVettore3(testataBolla.getVettore3());
        ddtTestata.setDataInizioTrp(testataBolla.getDataInizioTrp());
        ddtTestata.setOraInizioTrp(testataBolla.getOraInizioTrp());
        ddtTestata.setIdNumBolle(testataBolla.getRNumBolle());
        ddtTestata.setIdSerieNumBolle(testataBolla.getRSerieNumBolle());
        ddtTestata.setIdNumFat(testataBolla.getRNumFat());
        ddtTestata.setIdSerieNumFat(testataBolla.getRSerieNumFat());
        ddtTestata.setIdGiroConsegne(testataBolla.getRGiroConsegne());
        if(docVenTes.getStatoAvvSpedizione() == DocumentoVendita.STT_AVVSPED_NON_RICHIESTO)
        	ddtTestata.setSttAvvspe(DocumentoVendita.STT_AVVSPED_NO);
        //else if(docVenTes.getStatoAvvSpedizione() == DocumentoVendita.STT_AVVSPED_ESEGUITO)//Fix 36119
        else if((docVenTes.getStatoAvvSpedizione() == DocumentoVendita.STT_AVVSPED_ESEGUITO) && !(getAzione() == ReportDdtBollaTestata.RIS_COL))//Fix 36119
        	ddtTestata.setSttAvvspe(DocumentoVendita.STT_AVVSPED_DA_RIESEGUIRE);
        else
            ddtTestata.setSttAvvspe(docVenTes.getStatoAvvSpedizione());
        ddtTestata.setFlagRisUte1(testataBolla.getFlagRisUte1());
        ddtTestata.setFlagRisUte2(testataBolla.getFlagRisUte2());
        ddtTestata.setFlagRisUte3(testataBolla.getFlagRisUte3());
        ddtTestata.setFlagRisUte4(testataBolla.getFlagRisUte4());
        ddtTestata.setFlagRisUte5(testataBolla.getFlagRisUte5());
        ddtTestata.setStringaRisUte1(testataBolla.getStringaRisUte1());
        ddtTestata.setStringaRisUte2(testataBolla.getStringaRisUte2());
        ddtTestata.setNumRisUte1(testataBolla.getNumRisUte1());
        ddtTestata.setNumRisUte2(testataBolla.getNumRisUte2());
        ddtTestata.setStpBolla(testataBolla.getStpBolla());
        ddtTestata.getDatiComuniEstesi().setStato(testataBolla.getStato());
        ddtTestata.getDatiComuniEstesi().setIdUtenteCrz(testataBolla.getRUtenteCrz());
        ddtTestata.getDatiComuniEstesi().setIdUtenteAgg(testataBolla.getRUtenteAgg());
        ddtTestata.getDatiComuniEstesi().setTimestampCrz(testataBolla.getTimestamp());
        ddtTestata.getDatiComuniEstesi().setTimestampAgg(testataBolla.getTimestampAgg());
        riempiSchedaDiTrasporto(docVenTes);
        ddtTestata.setStatoGRD(testataBolla.isStampaGRD()?DdtTes.STATO_GRD_IN_ATTESA:DdtTes.STATO_GRD_NO);//Fix 31387
        //31361 inizio
		ddtTestata.setBatchJobId(testataBolla.getBatchJobId());
		ddtTestata.setDgtAttivo(isDocDgtEnabled());
		ddtTestata.setDataUltimaStpDDT(testataBolla.getTimestampAgg());
		ddtTestata.setIdReportModel(getReportId());
      
		String key = KeyHelper.buildObjectKey(new String[] {getIdAzienda(), getReportId()});
		DescrittoreStampaDgt descrStpDgt;
		try {
			descrStpDgt = DescrittoreStampaDgt.elementWithKey(key, PersistentObject.NO_LOCK);
	        if (descrStpDgt != null && descrStpDgt.getTipoDocumentoDigitale() != null) {
	        	ddtTestata.setIdTipoDocDgt(descrStpDgt.getIdTipoDocDgt());
	        }
		} 
		catch (SQLException e) {
			e.printStackTrace(Trace.excStream);
		}

		//ddtTestata.setIdStoricoSost();
		//ddtTestata.setDataUltimaSost();
		//31361 fine  
      }
      if (isUltimoDoc) {
        ddtTestata.setNumeroColli(testataBolla.getNumeroColli());
        ddtTestata.setPesoLordo(testataBolla.getPesoLordo());
        ddtTestata.setPesoNetto(testataBolla.getPesoNetto());
        ddtTestata.setVolume(testataBolla.getVolume());
        copiaCommentiDDTTes(ddtTestata, testataBolla);
      }
    }
  }

  protected void riempiSchedaDiTrasporto(DocumentoVendita docVen) {
	  if(docVen != null){
		  SchedaDiTrasportoDDT schedaTraspDDT = ddtTestata.getSchedaDiTrasportoDDT();
		  schedaTraspDDT.setIdAzienda(ddtTestata.getIdAzienda());
		  schedaTraspDDT.setIdAnnoDoc(ddtTestata.getIdAnnoDdt());
		  schedaTraspDDT.setIdNumeroDoc(ddtTestata.getIdNumeroDdt());
		  schedaTraspDDT.setTipoDdt(new Character(DdtTes.TIPO_DDT_VEN));
		  schedaTraspDDT.setCommittente(docVen.getCommittente());
		  schedaTraspDDT.setDesCommittente(docVen.getDesCommittente());
		  schedaTraspDDT.setCaricatore(docVen.getCaricatore());
		  schedaTraspDDT.setDesCaricatore(docVen.getDesCaricatore());
		  schedaTraspDDT.setProprietario(docVen.getProprietario());
		  schedaTraspDDT.setDesProprietario(docVen.getDesProprietario());
		  schedaTraspDDT.setDichiarazioni(docVen.getDichiarazioni());
		  schedaTraspDDT.setRTipoMerce(docVen.getRTipoMerce());
		  schedaTraspDDT.setDescrMerce(docVen.getDescrMerce());
		  schedaTraspDDT.setLuogoCarico(docVen.getLuogoCarico());
		  schedaTraspDDT.setLuogoScarico(docVen.getLuogoScarico());
		  schedaTraspDDT.setOsservazioni(docVen.getOsservazioni());
		  schedaTraspDDT.setIstruzioni(docVen.getIstruzioni());
		  schedaTraspDDT.setLuogoCompilazione(docVen.getLuogoCompilazione());
		  schedaTraspDDT.setDataCompilazione(docVen.getDataCompilazione());
		  schedaTraspDDT.setCompilatore(docVen.getCompilatore());
	  }
  }

protected void copiaCommentiDDTTes(it.thera.thip.base.comuniVenAcq.DdtTes ddtTestata,ReportDdtBollaTestata testataBolla){
    CommentServiceDoc commSrv = new it.thera.thip.base.comuniVenAcq.CommentServiceDoc();
    List commentiList = getCommentiHandlerDaTuttiGliTestata(testataBolla);
    Iterator iterator = commentiList.iterator();
    while (iterator.hasNext()) {
      CommentHandler commenti = (CommentHandler) iterator.next();
      try {
        commSrv.commentUseManagementGeneralList(commenti, ddtTestata.getCommentHandler(), entity, task);
      }
      catch (Exception ex) {
        ex.printStackTrace();
      }
    }
  }

  protected List getCommentiHandlerDaTuttiGliTestata(ReportDdtBollaTestata testataBolla) {
    List commHandlerList = new ArrayList();
    List docVenList = testataBolla.getDocsAccList();
	//Fix Inizio 41371 
    if(isStampaSingola )
    {
     docVenList = new ArrayList();
     docVenList.add(docVenTes);
    }
    //Fix Fine 41371
    Iterator it = docVenList.iterator();
    while (it.hasNext()) {
      DocumentoVendita docVen = (DocumentoVendita) it.next();
      CommentHandler commHandler = docVen.getCommentHandler();
      commHandlerList.add(commHandler);
    }
    return commHandlerList;
  }

  protected void riempiDDTRiga(ReportDdtBollaRiga rigaBolla,DocumentoVenditaRiga docVenRiga, boolean isPrimaria) {
	if(getAzione() == ReportDdtBollaTestata.PRESTAMPA)
		    return;    
    if(rigaBolla != null && rigaBolla.getTipoRiga() != TipoRiga.SPESE_MOV_VALORE){

      DdtRig ddtRiga = null;
      if (isPrimaria)
        ddtRiga = (DdtRigPrm) Factory.createObject(DdtRigPrm.class);
      else
        ddtRiga = (DdtRigSec) Factory.createObject(DdtRigSec.class);

      ddtRiga.setIdAzienda(Azienda.getAziendaCorrente());
      ddtRiga.setIdAnnoDdt(ddtTestata.getIdAnnoDdt());
      ddtRiga.setIdNumeroDdt(ddtTestata.getIdNumeroDdt());
      ddtRiga.setTipoDdt(ddtTestata.getTipoDdt());
      if (isPrimaria)
      {
        ddtRiga.setIdRigaDdt(cptIdRiga);
        cptIdRiga = new Integer(cptIdRiga.intValue() + 1);
        cptDetRiga = new Integer(1);
        ddtRiga.setIdDetRigaDdt(new Integer(0));
        ddtTestata.getRighe().add(ddtRiga);
        rigaPrm = (DdtRigPrm)ddtRiga;
      }
      else
      {
        ddtRiga.setIdRigaDdt(rigaPrm.getIdRigaDdt());
        ddtRiga.setIdDetRigaDdt(cptDetRiga);
        ((DdtRigPrm)rigaPrm).getRigheSecondarie().add(ddtRiga);
        cptDetRiga = new Integer(cptDetRiga.intValue() + 1);
        rigaSec = (DdtRigSec)ddtRiga;
      }
      copiaCommentiDDTRig(ddtRiga,docVenRiga);
      ddtRiga.setIdAnnoDocVen(rigaBolla.getIdAnnoDoc());
      ddtRiga.setIdNumeroDocVen(rigaBolla.getIdNumeroDoc());
      if(rigaBolla.getIdRigaDoc() != null)
        ddtRiga.setIdRigaDocVen(rigaBolla.getIdRigaDoc().intValue());
      if(rigaBolla.getIdDetRigaDoc() != null)
        ddtRiga.setIdDetRigaDocven(rigaBolla.getIdDetRigaDoc().intValue());
      ddtRiga.setIdMagazzino(rigaBolla.getRMagazzino());
      ddtRiga.setIdArticolo(rigaBolla.getRArticolo());
      ddtRiga.setDesArticolo(rigaBolla.getDesArticolo());
      //ddtRiga.setDesExtArticolo(rigaBolla.getDescrizioneArtClifor());//37058
      ddtRiga.setDesExtArticolo(rigaBolla.getDesArtClifor());//37058
      if(rigaBolla.getRConfigurazione() != null)
        ddtRiga.setIdConfigurazione(rigaBolla.getRConfigurazione().intValue());
      if(rigaBolla.getRVersioneRcs() != null)
        ddtRiga.setIdVersioneRcs(rigaBolla.getRVersioneRcs().intValue());
      ddtRiga.setIdUm(rigaBolla.getRUm());
      ddtRiga.setIdUmPrm(rigaBolla.getRUmPrm());
      ddtRiga.setIdUmSec(rigaBolla.getRUmSec());
      ddtRiga.setQtaUm(rigaBolla.getQtaUm());
      ddtRiga.setQtaUmPrm(rigaBolla.getQtaUmPrm());
      ddtRiga.setQtaUmSec(rigaBolla.getQtaUmSec());
      ddtRiga.setCoeffImpiegoCmp(rigaBolla.getCoeffImpiegoCmp());
      ddtRiga.setIdSpesa(rigaBolla.getRSpesa());
      ddtRiga.setImpPrcSpesa(rigaBolla.getImpPrcSpesa());
      ddtRiga.setSpesaPrc(rigaBolla.getSpesaPrc());
      ddtRiga.setBloQtaCmp(rigaBolla.getBloQtaCmp());
      ddtRiga.setFlagRisUte1(rigaBolla.getFlagRisUte1());
      ddtRiga.setFlagRisUte2(rigaBolla.getFlagRisUte2());
      ddtRiga.setFlagRisUte3(rigaBolla.getFlagRisUte3());
      ddtRiga.setFlagRisUte4(rigaBolla.getFlagRisUte4());
      ddtRiga.setFlagRisUte5(rigaBolla.getFlagRisUte5());
      ddtRiga.setStringaRisUte1(rigaBolla.getStringaRisUte1());
      ddtRiga.setStringaRisUte2(rigaBolla.getStringaRisUte2());
      ddtRiga.setNumRisUte1(rigaBolla.getNumRisUte1());
      ddtRiga.setNumRisUte2(rigaBolla.getNumRisUte2());
      ddtRiga.getDatiComuniEstesi().setStato(rigaBolla.getStato());
      ddtRiga.getDatiComuniEstesi().setIdUtenteCrz(rigaBolla.getRUtenteCrz());
      ddtRiga.getDatiComuniEstesi().setIdUtenteAgg(rigaBolla.getRUtenteAgg());
      ddtRiga.getDatiComuniEstesi().setTimestampCrz(rigaBolla.getTimestamp());
      ddtRiga.getDatiComuniEstesi().setTimestampAgg(rigaBolla.getTimestampAgg());
    }
  }

  protected void copiaCommentiDDTRig(it.thera.thip.base.comuniVenAcq.DdtRig ddtRiga, DocumentoVenditaRiga docVenRiga) {
    try {
    	CommentService.commentUseManagementGeneral(docVenRiga.getCommentHandler(), ddtRiga.getCommentHandler(), entity, task);
    }
    catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  protected void riempiDDTRigaLotto(ReportDdtBollaRiga rigaBolla) {
	if(getAzione() == ReportDdtBollaTestata.PRESTAMPA)
		    return;  
    if(rigaBolla != null)
    {
      DdtRigLot ddtRigaLot = null;
      if(isRigaLottoPrm)
        ddtRigaLot = (DdtRigPrmLot) Factory.createObject(DdtRigPrmLot.class);
      else
        ddtRigaLot = (DdtRigSecLot) Factory.createObject(DdtRigSecLot.class);

      ddtRigaLot.setIdAzienda(Azienda.getAziendaCorrente());
      if (isRigaLottoPrm) {
        ddtRigaLot.setIdAnnoDdt(rigaPrm.getIdAnnoDdt());
        ddtRigaLot.setIdNumeroDdt(rigaPrm.getIdNumeroDdt());
        ddtRigaLot.setTipoDdt(rigaPrm.getTipoDdt());
        ddtRigaLot.setIdRigaDdt(rigaPrm.getIdRigaDdt());
        ddtRigaLot.setIdDetRigaDdt(rigaPrm.getIdDetRigaDdt());
        rigaPrm.getRigheLotto().add(ddtRigaLot);
      }
      else {
        ddtRigaLot.setIdAnnoDdt(rigaSec.getIdAnnoDdt());
        ddtRigaLot.setIdNumeroDdt(rigaSec.getIdNumeroDdt());
        ddtRigaLot.setTipoDdt(rigaSec.getTipoDdt());
        ddtRigaLot.setIdRigaDdt(rigaSec.getIdRigaDdt());
        ddtRigaLot.setIdDetRigaDdt(rigaSec.getIdDetRigaDdt());
        rigaSec.getRigheLotto().add(ddtRigaLot);
      }
      ddtRigaLot.setIdArticolo(rigaBolla.getRArticolo());
      ddtRigaLot.setIdLotto(rigaBolla.getIdLotto());
      ddtRigaLot.setQtaUm(rigaBolla.getQtaUm());
      ddtRigaLot.setQtaUmPrm(rigaBolla.getQtaUmPrm());
      ddtRigaLot.setQtaUmSec(rigaBolla.getQtaUmSec());
      ddtRigaLot.setFlagRisUte1(rigaBolla.getFlagRisUte1());
      ddtRigaLot.setFlagRisUte2(rigaBolla.getFlagRisUte2());
      ddtRigaLot.setFlagRisUte3(rigaBolla.getFlagRisUte3());
      ddtRigaLot.setFlagRisUte4(rigaBolla.getFlagRisUte4());
      ddtRigaLot.setFlagRisUte5(rigaBolla.getFlagRisUte5());
      ddtRigaLot.setStringaRisUte1(rigaBolla.getStringaRisUte1());
      ddtRigaLot.setStringaRisUte2(rigaBolla.getStringaRisUte2());
      ddtRigaLot.setNumRisUte1(rigaBolla.getNumRisUte1());
      ddtRigaLot.setNumRisUte2(rigaBolla.getNumRisUte2());
      ddtRigaLot.getDatiComuniEstesi().setStato(rigaBolla.getStato());
      ddtRigaLot.getDatiComuniEstesi().setIdUtenteCrz(rigaBolla.getRUtenteCrz());
      ddtRigaLot.getDatiComuniEstesi().setIdUtenteAgg(rigaBolla.getRUtenteAgg());
      ddtRigaLot.getDatiComuniEstesi().setTimestampCrz(rigaBolla.getTimestamp());
      ddtRigaLot.getDatiComuniEstesi().setTimestampAgg(rigaBolla.getTimestampAgg());
    }
  }

  protected void gestioneOutputBatch() {
    output.println();
    PersDatiVen ptVen = PersDatiVen.getCurrentPersDatiVen();
    com.thera.thermfw.type.DateType dt = new com.thera.thermfw.type.DateType();
    output.println(ResourceLoader.getString(FILE_PROPERTIES, "DDT") + testataBolla.getIdAnnoDoc() + "/" + testataBolla.getIdNumeroDoc() + " " +
                   ResourceLoader.getString(FILE_PROPERTIES, "Del") + " " + dt.objectToString(testataBolla.getDataDoc()));
    output.println(ResourceLoader.getString(FILE_PROPERTIES, "DocAssoc"));
    if(testataBolla.getDocsAccList() != null && ptVen.isAccorpamentoDDT() && !isStampaSingola){
	    Iterator iter = testataBolla.getDocsAccList().iterator();
	    while (iter.hasNext()) {
	      DocumentoVendita docVen = (DocumentoVendita)iter.next();
	      String keyDoc = docVen.getKey();
	      String[] keys = KeyHelper.unpackObjectKey(keyDoc);
	      output.println(ResourceLoader.getString(FILE_PROPERTIES, "DocNum") + " " + keys[2] + " " +
	                     ResourceLoader.getString(FILE_PROPERTIES, "Anno") + " " + keys[1]);
	    }
    }
    else{	  
    	  String keyDoc = docVenTes.getKey();
    	  String[] keys = KeyHelper.unpackObjectKey(keyDoc);
    	  output.println(ResourceLoader.getString(FILE_PROPERTIES, "DocNum") + " " + keys[2] + " " +
          ResourceLoader.getString(FILE_PROPERTIES, "Anno") + " " + keys[1]);
    }
    output.println("\n");
  }

  public boolean generateSSD(AvailableReport avRep) throws Exception {
    if (getStampaInLingua() && (isDocDgtEnabled() || isSSDEnabled())) {
      output.println("\n");
      output.println(ResourceLoader.getString(FILE_PROPERTIES, "StampaInLingua") + " " + avRep.getLanguage());
    }
    return super.generateSSD(avRep);
  }
  
  protected void gestioneLogAttivita() {
	   String attivoLogNumBolla = ParametroPsn.getValoreParametroPsn("Std.LogNumBolla", "LogAttivo");
	   if (attivoLogNumBolla == null || attivoLogNumBolla.equals("N"))
		   return;
	  
	     try {
	    	 //Fix 26807 inizio
	  		 //LogTask.startLogTaskForced(DDT_TES_ENTITY, DDT_TES_TASK, true, testataBolla.getBatchJobId()+"");
	    	 DdtTestataVendita ddtTesVen = (DdtTestataVendita)Factory.createObject(DdtTestataVendita.class);
	    	 try {
				ddtTesVen.setEqual(ddtTestata);
			} catch (CopyException e) {
				e.printStackTrace();
			}
	    	 LogTask.startLogTaskForced(ddtTesVen, DDT_TES_TASK, true, testataBolla.getBatchJobId()+"");
	    	 //Fix 26807 fine
	     }
	     catch (SQLException ex) {
	       ex.printStackTrace();
	     }
  }
  

// Creazione riga Commento per scrivere il Riferimento del documento : annoDoc numeroDoc del DataDoc
protected void riempiReportDdtBollaRigaDoc(DocumentoVenditaRiga docVenRiga,int numTestata) {
      //...Creo un oggetto di tipo ReportDdtBollaRiga
      ReportDdtBollaRiga rigaBolla = (ReportDdtBollaRiga)Factory.createObject(ReportDdtBollaRiga.class.getName());

      // dati obbligatori
      rigaBolla.setBatchJobId(testataBolla.getBatchJobId());
      rigaBolla.setReportNr(reportNr);
      rigaBolla.setRigaJobId(numTestata);
      rigaBolla.setDetRigaJob(++iContatoreRighe);
      rigaBolla.setTipoRigaReport(DatiGeneraliFattura.TIPO_RIGA_REPORT_COMMENTO);
      rigaBolla.setStatoAvanzamento(docVenRiga.getStatoAvanzamento());
      rigaBolla.setRAzienda(docVenRiga.getIdAzienda());
      rigaBolla.setStatoSaldo(docVenRiga.isRigaSaldata());
      rigaBolla.setIdAnnoDoc(docVenRiga.getAnnoDocumento());
      rigaBolla.setIdNumeroDoc(docVenRiga.getNumeroDocumento());
      rigaBolla.setIdRigaDoc(docVenRiga.getNumeroRigaDocumento());
      rigaBolla.setIdDetRigaDoc(new Integer(0));
      if(docVenRiga.getTestata() != null)
        rigaBolla.setDataDoc(docVenRiga.getTestata().getDataDocumento());
      rigaBolla.setSplRiga(DocumentoBaseRiga.RIGA_PRIMARIA);
      rigaBolla.setTipoRiga(docVenRiga.getTipoRiga());

      rigaBolla.setStato(docVenRiga.getDatiComuniEstesi().getStato());
      rigaBolla.setRUtenteCrz(docVenRiga.getDatiComuniEstesi().getIdUtenteCrz());
      rigaBolla.setRUtenteAgg(docVenRiga.getDatiComuniEstesi().getIdUtenteAgg());
      rigaBolla.setTimestamp(docVenRiga.getDatiComuniEstesi().getTimestamp());
      rigaBolla.setTimestampAgg(docVenRiga.getDatiComuniEstesi().getTimestampAgg());

      // commento
      rigaBolla.setCommenti(getStringaRiferimentoDoc(docVenRiga));

      gestioneOriginePreferenziale(docVenRiga, rigaBolla);//Fix33992
      try {
         int rcr = rigaBolla.save();
      }
      catch(Exception e) {
         e.printStackTrace(Trace.excStream);
      }	
  }
  
  protected String getStringaRiferimentoDoc(DocumentoVenditaRiga riga) {
      String strDoc = null;
      DocumentoVendita docVenTes = (DocumentoVendita)riga.getTestata();
      String vsRifDataDoc = "";
      if (docVenTes != null) {
         if (docVenTes.getDataDocumento() ==  null)
        	 vsRifDataDoc = "";
         else  {
            DateType type = new DateType();
            vsRifDataDoc = type.objectToString(docVenTes.getDataDocumento());
         }
      }
         strDoc = ResourceLoader.getString(FILE_PROPERTIES, "Documento",lingua) +
         " " + riga.getAnnoDocumento() + " " +
         riga.getNumeroDocumento() + " " +
         ResourceLoader.getString(FILE_PROPERTIES, "RifData",lingua) + " "  +
         vsRifDataDoc;
    
      return strDoc;
   }
  
  protected void riempiInfoTestataDocumento(DocumentoVenditaRiga docVenRiga,List docsCommentiList,int numTestata){
	   // 
	    PersDatiVen ptVen = PersDatiVen.getCurrentPersDatiVen();
	    if (ptVen.getTipoPosCommBolla() != PersDatiVen.TESTATA_PIEDE_DOC) 
	    	return;
	    if(docsCommentiList == null || docsCommentiList.isEmpty())
	    	return;
	    
	      ReportDdtBollaRiga rigaCommento = (ReportDdtBollaRiga)Factory.createObject(ReportDdtBollaRiga.class.getName());
	      rigaCommento.setBatchJobId(testataBolla.getBatchJobId());
	      rigaCommento.setReportNr(reportNr);
	      rigaCommento.setRigaJobId(numTestata);
	      rigaCommento.setDetRigaJob(++iContatoreRighe);
	      rigaCommento.setTipoRigaReport(DatiGeneraliFattura.TIPO_RIGA_REPORT_INFO_DOC);
	      rigaCommento.setStatoAvanzamento(docVenRiga.getStatoAvanzamento());
	      rigaCommento.setRAzienda(docVenRiga.getIdAzienda());
	      rigaCommento.setStatoSaldo(docVenRiga.isRigaSaldata());
	      rigaCommento.setIdAnnoDoc(docVenRiga.getAnnoDocumento());
	      rigaCommento.setIdNumeroDoc(docVenRiga.getNumeroDocumento());
	      rigaCommento.setIdRigaDoc(docVenRiga.getNumeroRigaDocumento());
	      rigaCommento.setIdDetRigaDoc(new Integer(0));
	      if(docVenRiga.getTestata() != null)
	    	  rigaCommento.setDataDoc(docVenRiga.getTestata().getDataDocumento());
	      rigaCommento.setSplRiga(DocumentoBaseRiga.RIGA_PRIMARIA);
	      rigaCommento.setTipoRiga(docVenRiga.getTipoRiga());

	      rigaCommento.setStato(docVenRiga.getDatiComuniEstesi().getStato());
	      rigaCommento.setRUtenteCrz(docVenRiga.getDatiComuniEstesi().getIdUtenteCrz());
	      rigaCommento.setRUtenteAgg(docVenRiga.getDatiComuniEstesi().getIdUtenteAgg());
	      rigaCommento.setTimestamp(docVenRiga.getDatiComuniEstesi().getTimestamp());
	      rigaCommento.setTimestampAgg(docVenRiga.getDatiComuniEstesi().getTimestampAgg());

	      // commento
	      CommentiDocumento commPos = (CommentiDocumento) Factory.createObject(it.thera.thip.base.comuniVenAcq.CommentiDocumento.class);
	      
	      rigaCommento.setCommenti(commPos.formattaListaCommenti(docsCommentiList));

	      try {
	         int rcr = rigaCommento.save();
	      }
	      catch(Exception e) {
	         e.printStackTrace(Trace.excStream);
	      }	
  }
  
  protected void riempiInfoPiedeDocumento(DocumentoVenditaRiga docVenRiga,List docsCommentiList,int numTestata){
	    PersDatiVen ptVen = PersDatiVen.getCurrentPersDatiVen();
	    if (ptVen.getTipoPosCommBolla() != PersDatiVen.TESTATA_PIEDE_DOC) 
	    	return;
	    if(docsCommentiList == null || docsCommentiList.isEmpty())
	    	return;
	    
	      ReportDdtBollaRiga rigaCommento = (ReportDdtBollaRiga)Factory.createObject(ReportDdtBollaRiga.class.getName());
	      rigaCommento.setBatchJobId(testataBolla.getBatchJobId());
	      rigaCommento.setReportNr(reportNr);
	      rigaCommento.setRigaJobId(numTestata);
	      rigaCommento.setDetRigaJob(++iContatoreRighe);
	      rigaCommento.setTipoRigaReport(DatiGeneraliFattura.TIPO_RIGA_REPORT_INFO_DOC);
	      rigaCommento.setStatoAvanzamento(docVenRiga.getStatoAvanzamento());
	      rigaCommento.setRAzienda(docVenRiga.getIdAzienda());
	      rigaCommento.setStatoSaldo(docVenRiga.isRigaSaldata());
	      rigaCommento.setIdAnnoDoc(docVenRiga.getAnnoDocumento());
	      rigaCommento.setIdNumeroDoc(docVenRiga.getNumeroDocumento());
	      rigaCommento.setIdRigaDoc(docVenRiga.getNumeroRigaDocumento());
	      rigaCommento.setIdDetRigaDoc(new Integer(0));
	      if(docVenRiga.getTestata() != null)
	    	  rigaCommento.setDataDoc(docVenRiga.getTestata().getDataDocumento());
	      rigaCommento.setSplRiga(DocumentoBaseRiga.RIGA_PRIMARIA);
	      rigaCommento.setTipoRiga(docVenRiga.getTipoRiga());

	      rigaCommento.setStato(docVenRiga.getDatiComuniEstesi().getStato());
	      rigaCommento.setRUtenteCrz(docVenRiga.getDatiComuniEstesi().getIdUtenteCrz());
	      rigaCommento.setRUtenteAgg(docVenRiga.getDatiComuniEstesi().getIdUtenteAgg());
	      rigaCommento.setTimestamp(docVenRiga.getDatiComuniEstesi().getTimestamp());
	      rigaCommento.setTimestampAgg(docVenRiga.getDatiComuniEstesi().getTimestampAgg());

	      // commento
	      CommentiDocumento commPos = (CommentiDocumento) Factory.createObject(it.thera.thip.base.comuniVenAcq.CommentiDocumento.class);
	      
	      rigaCommento.setCommentiPiede(commPos.formattaListaCommenti(docsCommentiList));

	      try {
	         int rcr = rigaCommento.save();
	      }
	      catch(Exception e) {
	         e.printStackTrace(Trace.excStream);
	      }	
  }
  //Fix 24719 fine
  //Fix 26807 inizio
  public void impostaMultipleFiltriNumeroDDT(String listaString) {
	Vector colonne = condizioniWhere.getColonneFiltro();
	for (int i = 0; i < colonne.size(); i++) {
		ColonneFiltri colFiltro = (ColonneFiltri) colonne.elementAt(i);
		if (colFiltro.getClassAdName().equals("NumeroBolla")) {
			CondizioniFiltri.impostaFiltroLista(colFiltro, listaString);
		}
	}
  }
  
  public String getKeyDDTFormatatto(String azienda,String annoDDT,String numDDT) {
    		Object[] keyParts = {azienda, annoDDT, numDDT};
    		return KeyHelper.buildObjectKey(keyParts);
  }
  
  public boolean isDaDDT(){
	  return daDDT;
  }
  
  public void setDaDDT(boolean b){
	  daDDT = b;
  }
  
  public void riempiChiaviLavorati(){
	  if(!isDaDDT())
		  getChiaviLavorati().add(getKeyDocFormatatto(docVenTes.getKey()));
	  else{
		  String keyDDT = getKeyDDTFormatatto(docVenTes.getIdAzienda(),docVenTes.getAnnoBolla(),docVenTes.getNumeroBolla());
		  if(!getChiaviLavorati().contains(keyDDT))
	           getChiaviLavorati().add(keyDDT);
	  }
  }
  //Fix 26807 fine
  
  //Fix 27098 inizio
  //Documento vendita ha o no riga kit non gestito a magazzino che non ha righe secondarie o le ha ma sono tutte anullate. 
  protected boolean haveRigaKitNGMSenzaComponenti(DocumentoVendita docVenTes) {
	    List righe = docVenTes.getRigheOrdinate();
	    Iterator iter = righe.iterator();
	    while(iter.hasNext()){
	    	DocumentoVenRigaPrm docVenRiga = (DocumentoVenRigaPrm)iter.next();
		    Articolo articolo = docVenRiga.getArticolo();
		    if(articolo != null && articolo.getTipoParte() == ArticoloDatiIdent.KIT_NON_GEST)
		    {
		    	    List righeSec = ((DocumentoVenRigaPrm)docVenRiga).getRigheSecondarie();
				    if(righeSec == null || righeSec.isEmpty()){
				    	outputErrorRigaKitNGMSenzaCompMessage(docVenRiga);
				    	return true;
				    }
				    boolean haRigaValido = false;
				    Iterator iter1 = righeSec.iterator();
				    while(iter1.hasNext()){
				    	DocumentoVenRigaSec rigaSec = (DocumentoVenRigaSec)iter1.next();
				    	if(rigaSec.getStato() == DatiComuniEstesi.VALIDO)
				    		haRigaValido = true;
				    }
				    if(!haRigaValido){
				    	outputErrorRigaKitNGMSenzaCompMessage(docVenRiga);
				    	return true;
				    }
		    }
	    }
		return false;
  }

  
  protected void outputErrorRigaKitNGMSenzaCompMessage(DocumentoVenRigaPrm docVenRiga){
	  output.println("\n");
	  output.println(ResourceLoader.getString(FILE_PROPERTIES, "Riga")
	  			       + " " +docVenRiga.getAnnoDocumento() + "/" + docVenRiga.getNumeroDocumento()
	  			       + "/" + docVenRiga.getNumeroRigaDocumento()
	  	               + " " +ResourceLoader.getString(FILE_PROPERTIES, "NonRigheComp"));
	  output.println("\n");
  }
  //Fix 27098 fine


  //Fix 28124 - inizio
  /**
   * Consente di scrivere messaggi personalizzati sull'output del batch.
   * In caso di presenza di più documenti i messaggi personalizzati sono
   * relativi ad ogni documento, quindi vengono intervallati tra un messaggio
   * standard e l'altro e non tutti assieme alla fine 
   * @param docVen Documento vendita in stampa
   * @return La stringa di messaggi personalizzati da accodare a quella 
   *         standard
   */
  protected void gestioneOutputBatchPers(DocumentoVendita docVen) {
	
  }
  //Fix 28124 - fine

  //Fix 28846 - inizio
  protected boolean isDocumentoAccettato() {
	  return true;
  }
  //Fix 28846 - fine

  //Fix 31084 inizio
  protected int creaAvailableReportGRD() throws Exception {
      int rc = 0;
         //reportNr++;

         PersDatiVen pdVen = PersDatiVen.getCurrentPersDatiVen();
         if (pdVen.getIdReportGRD()==null)
        	 return 0;
         
         availableReportGRD = createNewReport(pdVen.getIdReportGRD());
         availableReportGRD.setLanguage(lingua);//Fix 14762
         //setPrintToolInterface((PrintingToolInterface)Factory.createObject(CrystalReportsInterface.class));

         //Fix 5055 PM Inizio
         //printToolInterface.fillUserParams(getParameters());
         //printToolInterface.fillEnum(getEnums());
         //Fix 5055 PM Fine

         String s = "";
         //Visto che non ci sono dati specifiche per questo report
         //i record nella tabella rpt sono registrate con il numero di report principale availableReport
         s = printToolInterface.generateDefaultWhereCondition(availableReport, ReportDdtBollaTestataTM.getInstance());
         availableReportGRD.setWhereCondition(s);
         try {
            rc = availableReportGRD.save();
            if (rc < 0)
               throw new Exception("\n*** ERRORE " + rc + " IN SALVATAGGIO AVAILABLE REPORT GRD ***");
         } catch(SQLException e) {
            output.println("\n*** ECCEZIONE IN SALVATAGGIO AVAILABLE REPORT GRD ***");
            throw e;
         }
      return rc;
   }
  
  //Permette di verificare se la Stampa Grd è attivo per il documento in corso (docVenTes)
  public boolean isStampaGrdAttivo()
  {
	  ModalitaConsegna modSped = null;
      PersDatiVen pdVen = PersDatiVen.getCurrentPersDatiVen();
      if (pdVen.getIdReportGRD()==null)
     	 return false;
	  
	  if(isStampaSingola )
		  modSped = getModalitaConsegna();
	  else
		  modSped = docVenTes.getModalitaConsegna();
	  
	  if (modSped==null || !modSped.isGestioneGRD())
		  return false;
	  
	  String idNaz = null;
	  Nazione nazione = null;
	  if (docVenTes.getTipoDestinatario()== TipoDestinatario.NUMERO_INDIRIZZO && docVenTes.getIndirizzo() != null )
		  nazione = docVenTes.getIndirizzo().getDatiIndirizzo().getNazione();
	  else if (docVenTes.getTipoDestinatario()== TipoDestinatario.CLIENTE_VEN  && docVenTes.getClienteDestinatario() != null)
		  idNaz = docVenTes.getClienteDestinatario().getIdNazione();
	  else if (docVenTes.getTipoDestinatario()== TipoDestinatario.MANUALE && docVenTes.getNazione() != null)
		  nazione = docVenTes.getNazione();
	  else
		  idNaz = docVenTes.getCliente().getIdNazione();

	  if (nazione == null && idNaz != null)
		try {
			nazione = Nazione.elementWithKey(idNaz, PersistentObject.NO_LOCK);
		} catch (SQLException e) {
			e.printStackTrace();
		}


	  if (nazione != null)
	  {
		  if (nazione.getCodIsoNaz() != null)
			  idNaz =  nazione.getCodIsoNaz();
		  else 
			  idNaz = nazione.getIdNazione();
		  //Fix 31483 Inizio
		  if (!nazione.getNazMbrCee())
			  return false;
		  //Fix 31483 Inizio
	  }

	  
	  if (idNaz !=null && !idNaz.equalsIgnoreCase("it"))
		  return true;
		  
	  return false;
  }

  
  //Return false in caso di errore nel delete 
  public boolean deleteAvailableReportSeNecessario()
  {
      if (iContatoreTestate == 0 && availableReport != null) {
          try {
            //int rc = cancellaAvailableReport();//Fix 21492
            int rc = availableReport.delete();//Fix 21492
            if (rc >= 0){
              ConnectionManager.commit();
              reportNr--;//Fix 21492
            }
            else
              ConnectionManager.rollback();
            //return false;//Fix 21492
          }
          catch (Exception e) {
            e.printStackTrace(Trace.excStream);
            return false;
          }
        }
        return true;
  }


  //Return false in caso di errore nel delete 
  public boolean deleteAvailableReportGRDSeNecessario()
  {
      if (!esisteReportGRD && availableReportGRD != null) {
          try {
            int rc = availableReportGRD.delete();
            if (rc >= 0){
              ConnectionManager.commit();
            }
            else
              ConnectionManager.rollback();
          }
          catch (Exception e) {
            e.printStackTrace(Trace.excStream);
            return false;
          }
        }
        return true;
  }
  
  
  //Fix 31084 Fine
  //Fix 31483 inizio
  //Indirizzo EMail Del Azienda currente : recuperato dal AnagraficaDiBase del Azienda
  String iIndirizzoEmailAzienda = null;
  public String getIndirizzoEmailAzienda()
  {
	  if (iIndirizzoEmailAzienda==null)
	  {
		  String idAzienda = Azienda.getAziendaCorrente();
		  try {
			AziendaPrimrose azienda = (AziendaPrimrose)AziendaPrimrose.elementWithKey(Azienda.getAziendaCorrente(), PersistentObject.NO_LOCK);
			AnagraficoDiBase anag = azienda.getAnagraficoDiBase();
			if (anag != null)
				iIndirizzoEmailAzienda = anag.getIndirizzoEmail();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		if (iIndirizzoEmailAzienda==null)
			iIndirizzoEmailAzienda = "";
		  
	  }
	  if (iIndirizzoEmailAzienda != null && iIndirizzoEmailAzienda.equals(""))
		  return null;
	  
	  return iIndirizzoEmailAzienda;
  }
  //Fix 31483 Fine
  
  //32011 inizio
  public synchronized void updateDatiBatchDdtTes(DdtTes ddtTestata) throws SQLException{
	  int rs = 0;
	  try {
         PreparedStatement ps = cUpdateDDTTes.getStatement();
         Database db = ConnectionManager.getCurrentDatabase();

         ps.setInt(1, ddtTestata.getBatchJobId());
         ps.setBoolean(2, ddtTestata.isDgtAttivo());
         db.setString(ps, 2, ddtTestata.isDgtAttivo()?Column.TRUE_CHAR+"":Column.FALSE_CHAR+"");         
         ps.setTimestamp(3, TimeUtils.getCurrentTimestamp());
         db.setString(ps,4,ddtTestata.getIdReportModel());
         db.setString(ps,5,ddtTestata.getIdTipoDocDgt());         
         
         db.setString(ps,6,ddtTestata.getIdAzienda());
         db.setString(ps,7,ddtTestata.getIdAnnoDdt());
         db.setString(ps,8,ddtTestata.getIdNumeroDdt());         
         db.setString(ps,9,ddtTestata.getTipoDdt().toString());

         rs = ps.executeUpdate();
       }
	  catch (SQLException ex) {
		  ex.printStackTrace(Trace.excStream);
		  throw ex;
	  }
	  finally {
		  if (rs > 0)
			  ConnectionManager.commit();
		  else
			  ConnectionManager.rollback();
	  }
  }
  //32011 fine
  
  //Fix 33992 Inizio
  public void gestioneOriginePreferenziale(DocumentoVenditaRiga riga , ReportDdtBollaRiga rigaRpt) {
	  if (riga instanceof DocumentoVenRigaPrm) {
		  ((DocumentoVenRigaPrm) riga).gestioneOriginePreferenziale();
		  rigaRpt.setGestOriginePref(riga.isGestOriginePref());
		  rigaRpt.setIdNazioneOrgPref(riga.getIdNazioneOrgPref());
		  rigaRpt.setDataFineValOrgPref(riga.getDataFineValOrgPref());
	  }
  }
  //Fix 33992 Fine
  
//Fix 34036 inizio
public void caricaAltriDatiTestata(DocumentoVendita docVenTes)
{
    if (docVenTes.getLineaCredito() != null)
    {
    	testataBolla.setCodiceIbanAZ(docVenTes.getLineaCredito().getCodiceIban());
    	testataBolla.setNumContoCorAZ(docVenTes.getLineaCredito().getNumContoCorrente());
    	if(docVenTes.getLineaCredito().getBancaAziendale() != null)
    		testataBolla.setCodiceBicAZ(docVenTes.getLineaCredito().getBancaAziendale().getCodiceBIC());
    	testataBolla.setCodiceCinAZ(docVenTes.getLineaCredito().getCodiceCin());
    	testataBolla.setIdLineaCredito(docVenTes.getIdLineaCredito());
    	testataBolla.setDesLineaCredito(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(docVenTes.getLineaCredito().getDescrizione(), lingua));            
    }
    testataBolla.setCodiceIBAN(docVenTes.getCodiceIBAN());
    testataBolla.setCodiceBicCli(recuperaCodiceBIC());
    AziendaEstesa az = docVenTes.getAziendaEstesa();
    if(az != null)
    	testataBolla.setCodEoriAzienda(az.getCodiceEORI() );
    if(docVenTes.getClienteFatturazione() != null)
    	testataBolla.setCodEoriCliFor(docVenTes.getClienteFatturazione().getCodiceEORI());
    else if(docVenTes.getCliente() != null) 
    	testataBolla.setCodEoriCliFor(docVenTes.getCliente().getCodiceEORI());
    
    if (docVenTes.getClienteFatturazione()!= null )
    	testataBolla.setIdDestinatarioFatturaPA(docVenTes.getClienteFatturazione().getIdDestinatarioFatturaPA());
    else if(docVenTes.getCliente() != null)  
    	testataBolla.setIdDestinatarioFatturaPA(docVenTes.getCliente().getIdDestinatarioFatturaPA());
    
    if (docVenTes.getClienteFatturazione()!= null)
    	testataBolla.setPecDestinatario(docVenTes.getClienteFatturazione().getPecDestinatario());
    else if(docVenTes.getCliente() != null)
    	testataBolla.setPecDestinatario(docVenTes.getCliente().getPecDestinatario());
    
    testataBolla.setNumeroRifIntestatario(docVenTes.getNumeroRifIntestatario());
    testataBolla.setDataRifIntestatario(docVenTes.getDataRifIntestatario());    	
}

public String recuperaCodiceBIC() {
	  String codiceBIC = "";
	  
	    char naturaPagamento = getNaturaPagamento();
	    if(naturaPagamento==TipoPagamento.EFFETTI){
	    		codiceBIC = getCodiceBICDaClienteBacha();
	    }
	    else
	    {
	        LineaCredito lineaCredito = docVenTes.getLineaCredito();
	        if(lineaCredito != null && lineaCredito.getBancaAziendale() != null)
	        	codiceBIC = lineaCredito.getBancaAziendale().getCodiceBIC();
	    }
	    
	  return codiceBIC ;
}

public char getNaturaPagamento()
{
	  char naturaPagamento = TipoPagamento.RIMESSA_DIRETTA;
	  if(docVenTes !=null && docVenTes.getModalitaPagamento()!=null && docVenTes.getModalitaPagamento().getRate() !=null && !docVenTes.getModalitaPagamento().getRate().isEmpty()) { 
		  ModalitaPagamentoRata rata = (ModalitaPagamentoRata)docVenTes.getModalitaPagamento().getRate().get(0);  
		  if(rata !=null && rata.getTipoPagamento() !=null ) { 
		    naturaPagamento=rata.getTipoPagamento().getNaturaPagamento();
	    }
	  }
	  return naturaPagamento;
}

public String getCodiceBICDaClienteBacha() {
	
	  if (docVenTes == null || docVenTes.getIdentificativoBanca() == null) 
		  return "";
	  
	  ClienteVendita cliVen = docVenTes.getClienteFatturazione();
	  if (cliVen==null)
	  	cliVen = docVenTes.getCliente();
	  
	  String idcli = cliVen.getIdCliente();
	  if (idcli !=null)
		  idcli = idcli.replaceAll("'", "''");
	  
	  String where = ClienteBancaPrimroseTM.ID_AZIENDA + " = '" +docVenTes.getIdAzienda()+ "' AND " + ClienteBancaPrimroseTM.ID_CLIENTE + " = '" + idcli + "'" ;
	  boolean codificaSIA = docVenTes.getIdentificativoBanca().isCodificaSIA();
	  String codiceABICAB = docVenTes.getIdentificativoBanca().getBancaABICABKey();
	  String idBancaNonABI = docVenTes.getIdentificativoBanca().getBancaNonABICABKey();
	  String numContoCor = docVenTes.getContoCorrente();
	  String codiceIBAN = docVenTes.getCodiceIBAN();
	  List clienteBanche;
	try {
		clienteBanche = ClienteBanca.retrieveList(where, ClienteBancaPrimroseTM.PRIORITA, false);
		Iterator i = clienteBanche.iterator() ;
		  while (i.hasNext()) {
			  ClienteBanca banca = (ClienteBanca) i.next();
			  if(banca.getStato() == DatiComuniEstesi.VALIDO) {
				  if((banca.getIdentificativoBanca().isCodificaSIA() == codificaSIA) &&
					  (Utils.areEqual(banca.getIdentificativoBanca().getBancaABICABKey(), codiceABICAB)) &&
					  (Utils.areEqual(banca.getIdentificativoBanca().getBancaNonABICABKey(),idBancaNonABI)) &&
					  (Utils.areEqual(banca.getNumContoCorrente(),numContoCor)) &&
					  (Utils.areEqual(banca.getCodiceIBAN(),codiceIBAN)))
					  return banca.getCodiceBIC() ;
			  }
		  }
	} catch (SQLException e) {e.printStackTrace();
	} catch (ClassNotFoundException e) {e.printStackTrace();
	} catch (InstantiationException e) {e.printStackTrace();
	} catch (IllegalAccessException e) {e.printStackTrace();
	}
	  
	  return "" ;
}

public void caricaAltriDatiRiga(DocumentoVenditaRiga riga, ReportDdtBollaRiga rigaBolla)
{
	if(riga.getArticolo() != null)
	{
		rigaBolla.setNomenclaturaDog(riga.getArticolo().getNomenclaturaDog());
		rigaBolla.setIdLineaProdotto(riga.getArticolo().getIdLineaProdotto());
		if (riga.getArticolo().getLineaProdotto() !=null)
			rigaBolla.setDesLineaProd(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getLineaProdotto().getDescrizione(), lingua));
		rigaBolla.setIdMacroFamiglia(riga.getArticolo().getIdMacroFamiglia());
		if (riga.getArticolo().getMacroFamiglia() != null )
			rigaBolla.setDesMacroFamiglia(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getMacroFamiglia().getDescrizione(), lingua));

		rigaBolla.setIdSubFamiglia(riga.getArticolo().getIdSubFamiglia());
		if (riga.getArticolo().getSubFamiglia() != null )
			rigaBolla.setDesSubFamiglia(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getSubFamiglia().getDescrizione(), lingua));

		rigaBolla.setIdMicroFamiglia(riga.getArticolo().getIdMicroFamiglia());
		if (riga.getArticolo().getMicroFamiglia() != null )
			rigaBolla.setDesMicroFamiglia(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getMicroFamiglia().getDescrizione(), lingua));

		rigaBolla.setIdClasseA(riga.getArticolo().getIdClasseA());
		if (riga.getArticolo().getClasseA() != null)
			rigaBolla.setDesClasseA(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseA().getDescrizione(), lingua));
		rigaBolla.setIdClasseB(riga.getArticolo().getIdClasseB());
		if (riga.getArticolo().getClasseB() != null)
			rigaBolla.setDesClasseB(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseB().getDescrizione(), lingua));
		rigaBolla.setIdClasseC(riga.getArticolo().getIdClasseC());
		if (riga.getArticolo().getClasseC() != null)
			rigaBolla.setDesClasseC(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseC().getDescrizione(), lingua));
		rigaBolla.setIdClasseD(riga.getArticolo().getIdClasseD());
		if (riga.getArticolo().getClasseD() != null)
			rigaBolla.setDesClasseD(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseD().getDescrizione(), lingua));
		rigaBolla.setIdClasseE(riga.getArticolo().getIdClasseE());
		if (riga.getArticolo().getClasseE() != null)
			rigaBolla.setDesClasseE(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseE().getDescrizione(), lingua));
		
		rigaBolla.setIdLineaCommerciale(riga.getArticolo().getIdLineaCommerciale());
		if (riga.getArticolo().getLineaCommerciale() != null)
			rigaBolla.setDesLineaCommerciale(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getLineaCommerciale().getDescrizione(), lingua));
		
		rigaBolla.setIdGruppoProdotto(riga.getArticolo().getIdGruppoProdotto());
		if(riga.getArticolo().getGruppoProdotto() != null)
			rigaBolla.setDesGruppoProdotto(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getGruppoProdotto().getDescrizione(), lingua));
		rigaBolla.setIdClasseMateriale(riga.getArticolo().getIdClasseMateriale());
		if (riga.getArticolo().getClasseMateriale() != null)
			rigaBolla.setDesClasseMateriale(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseMateriale().getDescrizione(), lingua));
		rigaBolla.setIdClasseFiscale(riga.getArticolo().getIdClasseFiscale());
		if(riga.getArticolo().getClasseFiscale() != null)
			rigaBolla.setDesClasseFiscale(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseFiscale().getDescrizione(), lingua));
		rigaBolla.setIdClasseFiscale(riga.getArticolo().getIdClasseFiscale());
		if(riga.getArticolo().getClasseFiscale() != null)
			rigaBolla.setDesClasseFiscale(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getClasseFiscale().getDescrizione(), lingua));	
		rigaBolla.setDescrLungaArt(ImportiDocumentoOrdineUtil.getDescrizioneLungaInLingua(riga.getArticolo().getDescrizioneArticoloNLS(), lingua));
		rigaBolla.setURLImmaginePicArt(riga.getArticolo().getURLImmaginePic());
		rigaBolla.setURLImmagineMedArt(riga.getArticolo().getURLImmagineMed());
		rigaBolla.setURLImmagineGraArt(riga.getArticolo().getURLImmagineGra());
	
	}
	if (riga.getUMRif() != null)
		rigaBolla.setDesUMFiscaleRiferimento(riga.getUMRif().getUnitaMisuraFsc());
	if (riga.getUMPrm() !=null)
		rigaBolla.setDesUMFiscalePrimaria(riga.getUMPrm().getUnitaMisuraFsc());
	if (riga.getUMSec() !=null)
		rigaBolla.setDesUMFiscaleSecondaria(riga.getUMSec().getUnitaMisuraFsc());
	
	if(riga.getSconto() != null)
	{
		rigaBolla.setCodScontoSC01(riga.getSconto().getPrcSconto01());
		rigaBolla.setCodScontoSC02(riga.getSconto().getPrcSconto02());
		rigaBolla.setCodScontoSC03(riga.getSconto().getPrcSconto03());
		rigaBolla.setCodScontoSC04(riga.getSconto().getPrcSconto04());
		rigaBolla.setCodScontoSC05(riga.getSconto().getPrcSconto05());
		rigaBolla.setCodScontoSC06(riga.getSconto().getPrcSconto06());
		rigaBolla.setCodScontoSC07(riga.getSconto().getPrcSconto07());
		rigaBolla.setCodScontoSC08(riga.getSconto().getPrcSconto08());
		rigaBolla.setCodScontoSC09(riga.getSconto().getPrcSconto09());
		rigaBolla.setCodScontoSC10(riga.getSconto().getPrcSconto10());
	}
	
	if(riga.getScontoModalita() != null)
	{	
		rigaBolla.setScontoModSC01(riga.getScontoModalita().getPrcSconto01());
		rigaBolla.setScontoModSC02(riga.getScontoModalita().getPrcSconto02());
		rigaBolla.setScontoModSC03(riga.getScontoModalita().getPrcSconto03());
		rigaBolla.setScontoModSC04(riga.getScontoModalita().getPrcSconto04());
		rigaBolla.setScontoModSC05(riga.getScontoModalita().getPrcSconto05());
		rigaBolla.setScontoModSC06(riga.getScontoModalita().getPrcSconto06());
		rigaBolla.setScontoModSC07(riga.getScontoModalita().getPrcSconto07());
		rigaBolla.setScontoModSC08(riga.getScontoModalita().getPrcSconto08());
		rigaBolla.setScontoModSC09(riga.getScontoModalita().getPrcSconto09());
		rigaBolla.setScontoModSC10(riga.getScontoModalita().getPrcSconto10());	
	}
			
	//DescrizioneArticolo
	String descArt = ImportiDocumentoOrdineUtil.getDescrizioneInLinguaDaEstesa(riga.getArticolo().getDescrizioneArticoloNLS(), lingua);
	rigaBolla.setDescrizioneArticolo(descArt);
	
	//DescrizioneExtArticolo
	descArt = ImportiDocumentoOrdineUtil.getDescrizioneInLingua(riga.getArticolo().getDescrizioneArticoloNLS(), lingua);		
	rigaBolla.setDescrizioneExtArticolo(descArt);
	
	//DescrizioneArticoloRiga
	descArt = riga.getDescrizioneArticolo();
	if( getStampaInLingua() )
	{
		if (descArt != null && descArt.equals(riga.getArticolo().getDescrizioneArticoloNLS().getDescrizione()))
			descArt = rigaBolla.getDescrizioneArticolo();
	}
	rigaBolla.setDescrizioneArticoloRiga(descArt);

	//DescrizioneExtArticoloRiga
	descArt = riga.getDescrizioneExtArticolo();
	if( this.getStampaInLingua() )
	{
		if (descArt != null && descArt.equals(riga.getArticolo().getDescrizioneArticoloNLS().getDescrizioneEstesa()))
			descArt = rigaBolla.getDescrizioneExtArticolo();
	}
	rigaBolla.setDescrizioneExtArticoloRiga(descArt);

	//DescrizioneArticoloExtCliente
	ArticoloIntestatario artCli = riga.getArticoloIntestatario();
	if(artCli!= null)
		rigaBolla.setDescrizioneExtArticoloCliente(ImportiDocumentoOrdineUtil.getDescrizioneInLingua(artCli.getDescrizioneEst(), lingua));
	riga.setArticoloIntestatario(null); //Fix 34357 PM

}
//Fix 34036 fine

  //Fix 34348 - inizio
  protected void operazioniPrimoDocPers(DocumentoVendita docVenTes) {
  
  }
  //Fix 34348 - fine

  //Fix 34589 inizio
  public boolean getRecuparaDescExtDaArt()
  {
		  return PersDatiVen.getRecuparaDescExtDaArt();
  }
  //Fix 34589 fine
  
  //Fix 37772 Inizio
  public ErrorMessage checkBeneLocazione() {
		try {
			DocumentoVendita docVen = DocumentoVendita.elementWithKey(getNumeroDocumento(), PersistentObject.NO_LOCK);
			if (docVen != null && docVen.getRighe() != null) {
				Iterator iter = docVen.getRighe().iterator();
				while (iter.hasNext()) {
					DocumentoVenditaRiga docVenRigaPrm = (DocumentoVenditaRiga) iter.next();
					OrdineServizio ordSrv = docVenRigaPrm.getOrdineServizio();
					if (ordSrv != null && ordSrv.getTipoOrdine() == OrdineServizio.TP_NOLEGGIO
							&& ordSrv.getBene() != null && ordSrv.getBene().getLOTipoLocaz() != AnagraficaBeniPO.AZIENDA_LOCAZ
							&& docVen.getCausale().getTipoBolla() == CausaleDocumentoVendita.DDT)
						return new ErrorMessage("THIP_TN980", true, ordSrv.getIdBene());
				}
			}
		} catch (SQLException e) {
			e.printStackTrace(Trace.excStream);
		}
		return null;
  }
  //Fix 37772 Fine
  //Fix 38184 inizio
	public void fillDatiClienteDestSSD(DocumentoVendita docVenTes) {
		ClienteVendita cliente = (docVenTes.getClienteDestinatario() != null) ? docVenTes.getClienteDestinatario(): docVenTes.getCliente();
		testataBolla.setIdClienteDestSSD(cliente.getIdCliente());
	}
  //Fix 38184 fine
	//Fix 44475 inizio
	public boolean isRigaMerceAValore(DocumentoVenditaRiga docVenRiga) {
	      CausaleRigaDocVen causaleRiga = docVenRiga.getCausaleRiga();
	      if (causaleRiga != null && causaleRiga.getTipoRiga() == TipoRiga.MERCE &&	causaleRiga.isRigaMerceAValore())
	      	return true;
	      else
	    	  return false;
	}
	//Fix 44475 fine
}
