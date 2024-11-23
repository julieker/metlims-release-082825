// Updated by Julie Keros June 2 2020
package edu.umich.brcf.shared.layers.service;
import java.util.LinkedHashSet;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import org.apache.poi.xwpf.converter.pdf.PdfConverter;
import org.apache.poi.xwpf.converter.pdf.PdfOptions;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.wicket.Session;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import edu.umich.brcf.metabolomics.layers.dao.CompoundDAO;
import edu.umich.brcf.metabolomics.layers.domain.Compound;
import edu.umich.brcf.shared.layers.dao.AliquotDAO;
import edu.umich.brcf.shared.layers.dao.AssayDAO;
import edu.umich.brcf.shared.layers.dao.ExperimentDAO;
import edu.umich.brcf.shared.layers.dao.ExperimentNotesDAO;
import edu.umich.brcf.shared.layers.dao.InventoryDAO;
import edu.umich.brcf.shared.layers.dao.LocationDAO;
import edu.umich.brcf.shared.layers.dao.ProcessTrackingDAO;
import edu.umich.brcf.shared.layers.dao.SampleDAO;
import edu.umich.brcf.shared.layers.dao.UserDAO;
import edu.umich.brcf.shared.layers.domain.Aliquot;
import edu.umich.brcf.shared.layers.domain.Assay;
import edu.umich.brcf.shared.layers.domain.AssayAliquot;
import edu.umich.brcf.shared.layers.domain.Experiment;
import edu.umich.brcf.shared.layers.domain.ExperimentAliquot;
import edu.umich.brcf.shared.layers.domain.ExperimentNotes;

import edu.umich.brcf.shared.layers.domain.Inventory;
import edu.umich.brcf.shared.layers.domain.Location;
import edu.umich.brcf.shared.layers.domain.StandardProtocol;
import edu.umich.brcf.shared.layers.dto.AliquotDTO;
import edu.umich.brcf.shared.panels.login.MedWorksSession;
import edu.umich.brcf.shared.util.io.StringUtils;
import edu.umich.brcf.shared.util.structures.PrintableBarcode;
import edu.umich.brcf.shared.util.utilpackages.DateUtils;
import edu.umich.brcf.shared.util.utilpackages.FileUtils;

@Transactional
public class ExperimentNotesService 
    {	
	ExperimentNotesDAO experimentNotesDao;
	public ExperimentNotesDAO getExperimentNotesDao()
		{
		return experimentNotesDao;
		}

	public void setExperimentNotesDao(ExperimentNotesDAO experimentNotesDao) 
		{
		this.experimentNotesDao = experimentNotesDao;
		}
	
	// issue 61
	public ExperimentNotes loadById(String expNotesId) 
		{
		
		return experimentNotesDao.loadById(expNotesId);    
		}
	
	// issue 100 put deleteAssayAliquot outside of the loop
	/* public void saveExperimentNotes (Experiment experiment, Assay assay, byte [] imgContents )
		{
		// issue 196
	        //assay = assayDao.loadAssayByID(assay.getAssayId());
		experimentNotesDao.createExperimentNotes(ExperimentNotes.instance(experiment, assay, imgContents));
		} */
	
	
	 public void saveExperimentNotes (Experiment experiment, Assay assay, byte [] imgContents, int batchId, String fileName, String modeStr, String notes )
		{
		// issue 196
	        //assay = assayDao.loadAssayByID(assay.getAssayId());
		
		if (fileName.indexOf(".docx") > -1)
			{
		
			imgContents = convertToPDFPoi(ExperimentNotes.instance(experiment, assay, imgContents, batchId, fileName, modeStr, notes));
			fileName = fileName.replace("docx", "pdf");
			}
	
		

		experimentNotesDao.createExperimentNotes(ExperimentNotes.instance(experiment, assay, imgContents, batchId, fileName,modeStr, notes));
		}
	
	 ////////////////
	 
      
	 
	///////// 
	 public void saveExperimentNotes (Experiment experiment, Assay assay, byte [] imgContents, int batchId, String fileName, String modeStr, String noteType,  List <Object[]> updateNewInformation )
		{
		// issue 196
	        //assay = assayDao.loadAssayByID(assay.getAssayId());
	//	System.out.println("------>IN save experiment notes: here is count of string:" + notes.size());
		if (!StringUtils.isEmptyOrNull(fileName)    &&    fileName.indexOf(".docx") > -1 )
			{
		
			imgContents = convertToPDFPoi(ExperimentNotes.instance(experiment, assay, imgContents, batchId, fileName, modeStr, noteType));
			fileName = fileName.replace("docx", "pdf");
			}
		   
		 experimentNotesDao.createExperimentNotes(ExperimentNotes.instance(experiment, assay, imgContents, batchId, fileName,modeStr, noteType));
//		 System.out.println("here is notes count:" + notes.size());
//		 
//		 LinkedHashSet<String> uniqueNotes = new LinkedHashSet<>(notes);
//		 ArrayList<String> uniqueNoteList = new ArrayList<>(uniqueNotes);     
//		 
	  
		 	/// create unique strings....for new 
			///
			///
			///
			///
		
         List <String> newStringsToInsert = new ArrayList <String> ();
		 for (int ii = 0; ii< updateNewInformation.size(); ii++ )
		 	{
			 if (updateNewInformation.get(ii)[0].toString().contains("new") ) 
			 	 {
				 newStringsToInsert .add(updateNewInformation.get(ii)[1].toString());  

			 	 }
		 	}
		 
		 LinkedHashSet<String> uniqueNewStrings= new LinkedHashSet<>(newStringsToInsert);
		 ArrayList <String>  uniqueNewStringsList = new ArrayList<> (uniqueNewStrings);
		
	
		 
		 
		 for (String lstring : uniqueNewStringsList)
		 	{
			
			 LocalDate currentDate = LocalDate.now();
		 	 DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyddMM");    
		     String formattedDate = currentDate.format(formatter);
		 	   
		 	 lstring = lstring + "  -- (" + ((MedWorksSession) Session.get())
							.getCurrentUserName() + " " + formattedDate + ")";   
		 
		 	 
			 experimentNotesDao.createExperimentNotes(ExperimentNotes.instance(experiment, assay, imgContents, batchId, null,modeStr, noteType, lstring));
		 	}
			 
		 for (int ii = 0; ii< updateNewInformation.size(); ii++ )	 
			{
			////System.out.println("going through loop...." + "here is update:" + updateNewInformation.get(ii)[1]);
			if (updateNewInformation.get(ii)[0].toString().contains("new") )    
				continue;
				///{
				/// create unique strings....
				///
				
				///
				///
				/// System.out.println("going to create notes.....");
				/// experimentNotesDao.createExperimentNotes(ExperimentNotes.instance(experiment, assay, imgContents, batchId, null,modeStr, noteType, updateNewInformation.get(ii)[1].toString()));
				//}         
			else     
				{
				LocalDate currentDate = LocalDate.now();
			 	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyddMM");
			    String formattedDate = currentDate.format(formatter);    
			 	   
			    updateNewInformation.get(ii)[1] = updateNewInformation.get(ii)[1].toString() + "  -- (" + ((MedWorksSession) Session.get())
								.getCurrentUserName() + " " + formattedDate + ")";
				
				experimentNotesDao.updateExperimentNotes(updateNewInformation.get(ii)[0].toString(), updateNewInformation.get(ii)[1].toString());
			//	ExperimentNotes lexperimentNote = loadById(updateNewInformation.get(ii)[0].toString());
			//	System.out.println("....here is the experiment notes id:" + lexperimentNote.getExpNotesID());
			//	lexperimentNote.update(experiment, assay, imgContents, batchId, fileName, modeStr, noteType, updateNewInformation.get(ii)[1].toString());
				//// experimentNotesDao.....            
				}
			}
		 
		 
/*    for (String lilnote : uniqueNoteList)
        {
 	   LocalDate currentDate = LocalDate.now();
 	   DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyddMM");
        String formattedDate = currentDate.format(formatter);
 	   
 	   lilnote = lilnote + "  -- (" + ((MedWorksSession) Session.get())
					.getCurrentUserName() + " " + formattedDate + ")";
 	   
 	   experimentNotesDao.createExperimentNotes(ExperimentNotes.instance(experiment, assay, imgContents, batchId, null,modeStr, noteType, lilnote));
        
        }
    
    */
		 
		 
   	} 
	
	
	public void deleteExperimentNotes(String eid, String aid)            
		{
		
		experimentNotesDao.deleteExperimentNotes(eid, aid);
		}
	
	
	public byte [] convertToPDFPoi(ExperimentNotes experimentNotes) 
	    {	
	  //  String docPath = System.getProperty("catalina.base") + "/work/" + "LC11-20240719-EX01409-MoTrPACplasmabatch1.docx";
		String docPath = System.getProperty("catalina.base") + "/work/" + experimentNotes.getFileName();
	   
		//String pdfPath = System.getProperty("catalina.base") + "/work/" +  "LC11-20240719-EX01409-MoTrPACplasmabatch1.docx".replace(".docx",  ".pdf");
		String pdfPath = System.getProperty("catalina.base") + "/work/" +  experimentNotes.getFileName().replace(".docx",  ".pdf");
		try 
	        {	
		    File file = new File(docPath);			  
		    writeToOutputStreamdoc(  experimentNotes, System.getProperty("catalina.base") + "/work/" );		    
	        InputStream doc = new FileInputStream(new File(docPath));	            
	        XWPFDocument document = new XWPFDocument(doc);
	        PdfOptions options = PdfOptions.create(); 
	        File pdfFile = new File(pdfPath);
	        File docFile = new File(docPath);
	        OutputStream out = new FileOutputStream(new File(pdfPath));
	        PdfConverter.getInstance().convert(document, out, options);	
	        byte [] bytesFrompdf = FileUtils.getBytes(pdfPath);
	        if (new File(docPath).isFile())
	    	    docFile.delete();
	        if (new File(pdfPath).isFile())
	    	    pdfFile.delete();	         
	        return bytesFrompdf;	            
	        } 
	    catch (Exception e) 
	        {
	        e.printStackTrace();
	        return null;
	        }
	    }
	
	
	
	 public static void writeToOutputStreamdoc( ExperimentNotes experimentNotes , String wDir)
	    {
		// JAK issue 170 write file out to output stream into working directory
	    byte[] contents = experimentNotes.getimgContents();		
		FileOutputStream fileOuputStream = null;
	    try 
	       {	
	       String fileName = null;
	       if (edu.umich.brcf.shared.util.utilpackages.StringUtils.isNullOrEmpty(experimentNotes.getFileName()))
	   			{
	   		
	   			fileName  =   "defaultFileName.png"; 
	   			}
   			else
	   			{
	   			fileName =  experimentNotes.getFileName(); 
	   
	   			}
	      
	       fileOuputStream = new FileOutputStream( wDir + fileName);
	 
	       fileOuputStream.write(contents);	          
	       fileOuputStream.close();	       
	       } 
	    catch (IOException e) 
	       {
	       e.printStackTrace();	            
	       }
	    catch (Exception e) 
	       {
	       e.printStackTrace();	            
	       }		
		}
	
	
	
	// Issue 192
    public static void writeToOutputStream( ExperimentNotes experimentNotes , String wDir)
	    {
		// JAK issue 170 write file out to output stream into working directory
	    byte[] contents = experimentNotes.getimgContents();		
		FileOutputStream fileOuputStream = null;
	    try 
	       {		        	 
	       String fileName = "icecreamsep19.png";
	       fileOuputStream = new FileOutputStream( wDir + fileName);
	
	       fileOuputStream.write(contents);	          
	       fileOuputStream.close();	       
	       } 
	    catch (IOException e) 
	       {
	       e.printStackTrace();	            
	       }
	    catch (Exception e) 
	       {
	       e.printStackTrace();	            
	       }		
		}
    
    
    public List <String> maxIdExperimentNotes(String eid, String aid, int batchId)
		{
    	return experimentNotesDao.maxIdExperimentNotes(eid, aid, batchId);
		}
    
    public List <String> maxIdExperimentNotes(String eid, String aid, int batchId, String mode, String note_type)
 		{
     	return experimentNotesDao.maxIdExperimentNotes(eid, aid, batchId, mode, note_type);
 		}
    
    
    public List <String> grabFileNames(String eid, String aid, int batchId)
		{
	
	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
		
		return experimentNotesDao.grabFileNames(eid, aid, batchId);
		}
    
    public List <String> grabFileNames(String eid, String aid, int batchId, String mode, String note_type)
 		{
 	
 	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
 		
 		return experimentNotesDao.grabFileNames(eid, aid, batchId, mode, note_type);
 		}
    
    
    public List <Object[]> grabFileNamesIds(String eid, String aid, int batchId)
  		{
  	
  	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
  		
  		return experimentNotesDao.grabFileNamesIds(eid, aid, batchId);
  		}
    
    public List <Object[]> grabFileNamesIds(String eid, String aid, int batchId,  String mode, String note_type)
  		{
  	
  	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
  		
  		return experimentNotesDao.grabFileNamesIds(eid, aid, batchId, mode, note_type);
  		}
    

    // leave off here....
    public List<String>  grabNotes(String eid, String aid, int batchId )
		{
	
	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
		
		return experimentNotesDao.grabNotes(eid, aid, batchId);
		} 
    
  /* keep eye out   public List<String>  grabNotes(String eid, String aid, int batchId, String mode, String note_type )
		{
	
	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
		
		return experimentNotesDao.grabNotes(eid, aid, batchId, mode, note_type);
		} */
    
    public List<Object []>  grabNotes(String eid, String aid, int batchId, String mode, String note_type )
		{
	
	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
		
		return experimentNotesDao.grabNotes(eid, aid, batchId, mode, note_type);
		}
    
	public void deleteExperimentNote(String enID)
		{
		
		experimentNotesDao.deleteExperimentNote(enID);
		}
	
	public boolean filealreadyexists (String eid, String aid, int batchId, String mode, String notetype, String filename)
		{
		return experimentNotesDao.filealreadyexists(eid, aid, batchId, mode, notetype, filename);
		}
	
	
    }
