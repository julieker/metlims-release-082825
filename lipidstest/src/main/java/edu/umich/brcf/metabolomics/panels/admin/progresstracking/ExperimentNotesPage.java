/*********************************
 * 

 * Created by Julie Keros Dec 1 2020
 */
package edu.umich.brcf.metabolomics.panels.admin.progresstracking;

import org.apache.wicket.Application;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.imageio.ImageIO;
import javax.inject.Inject;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Page;
import org.apache.wicket.ajax.AbstractDefaultAjaxBehavior;
import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.attributes.AjaxCallListener;
import org.apache.wicket.ajax.attributes.AjaxRequestAttributes;
import org.apache.wicket.ajax.attributes.IAjaxCallListener;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.ajax.markup.html.form.AjaxCheckBox;
import org.apache.wicket.ajax.markup.html.form.AjaxSubmitLink;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.extensions.ajax.markup.html.modal.ModalWindow;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.OnDomReadyHeaderItem;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.DropDownChoice;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.form.upload.FileUpload;
import org.apache.wicket.markup.html.form.upload.FileUploadField;
import org.apache.wicket.markup.html.image.Image;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.request.Request;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.resource.FileResourceStream;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.ResourceStreamNotFoundException;

import com.googlecode.wicket.jquery.core.JQueryBehavior;
import com.googlecode.wicket.jquery.core.Options;
import com.googlecode.wicket.jquery.ui.widget.dialog.DialogButton;
import com.mysql.jdbc.StringUtils;

import edu.umich.brcf.metabolomics.layers.domain.Compound;
import edu.umich.brcf.metabolomics.layers.service.CompoundService;
import edu.umich.brcf.metabolomics.layers.service.InventoryService;
import edu.umich.brcf.metabolomics.panels.admin.progresstracking.ProgressTrackingDefaultPage.ProgressTrackingDefaultForm;
import edu.umich.brcf.metabolomics.panels.lims.mixtures.MixtureInfo;
import edu.umich.brcf.metabolomics.panels.lims.newestprep.protocol.DocumentInlineFrame;
import edu.umich.brcf.metabolomics.panels.lims.newexperiment.EditExperiment;
import edu.umich.brcf.metabolomics.panels.lims.project.ProjectDetail2;
import edu.umich.brcf.shared.layers.domain.Aliquot;
import edu.umich.brcf.shared.layers.domain.Assay;
import edu.umich.brcf.shared.layers.domain.Experiment;
import edu.umich.brcf.shared.layers.domain.ExperimentNotes;
import edu.umich.brcf.shared.layers.domain.ProcessTracking;
import edu.umich.brcf.shared.layers.domain.ProcessTrackingDetails;
import edu.umich.brcf.shared.layers.domain.Project;
import edu.umich.brcf.shared.layers.domain.Workflow;
import edu.umich.brcf.shared.layers.dto.ExperimentDTO;
import edu.umich.brcf.shared.layers.dto.ProcessTrackingDetailsDTO;
import edu.umich.brcf.shared.layers.dto.UserDTO;
import edu.umich.brcf.shared.layers.service.AliquotService;
import edu.umich.brcf.shared.layers.service.AssayService;
import edu.umich.brcf.shared.layers.service.ExperimentNotesService;
import edu.umich.brcf.shared.layers.service.ExperimentService;
import edu.umich.brcf.shared.layers.service.MixtureService;
import edu.umich.brcf.shared.layers.service.ProcessTrackingService;
import edu.umich.brcf.shared.layers.service.ProjectService;
import edu.umich.brcf.shared.layers.service.UserService;
import edu.umich.brcf.shared.panels.login.MedWorksSession;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabContactLabelPanelTracking;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabPILabelPanel;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabPILabelPanelTracking;
import edu.umich.brcf.shared.util.FormatVerifier;
import edu.umich.brcf.shared.util.StringParser;
import edu.umich.brcf.shared.util.comparator.ProgressTrackDetailsComparator;
import edu.umich.brcf.shared.util.utilpackages.ListUtils;
import edu.umich.brcf.shared.util.widgets.AjaxPIField;
import org.apache.wicket.markup.MarkupCache;
import edu.umich.brcf.shared.layers.dto.ExperimentNotesDTO;
import org.apache.wicket.extensions.ajax.markup.html.IndicatingAjaxButton;
import org.apache.wicket.extensions.ajax.markup.html.IndicatingAjaxLink;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;

public class ExperimentNotesPage extends WebPage
	{
	//String thenotetext = "";
	ListView listView;
	ListView listViewNotes;
    List <TextField> updatedNotesList = new ArrayList <TextField> ();
    
    List <Object [] > updateInformation  = new ArrayList <Object []> ();
    
	private FileUploadField fileUploadField ;
	//FileUpload uploadFile = null;
	
	int indexForNotes = 0;
	private ArrayList<FileUpload> filesUploaded;
	ExperimentNotes experimentNotes ;
	//FileUpload upload = null;
	
	
	@SpringBean
	CompoundService compoundService;
	AjaxLink lnkResetAssignTo;    
	
	String gdateOnHoldString;
	String gdateCompletedString;
	WebMarkupContainer  imgContents;// leave off here]   
	WebMarkupContainer diviframe;       
	List <String> newNoteStrings = new ArrayList <String> ();
	List <String> updatedNoteStrings = new ArrayList <String> ();
	// issue 61              
	@SpringBean 
	AliquotService aliquotService;    
	    
	@SpringBean
	AssayService assayService;     
	ProcessTrackingDetails procTracDetails ;	
	@SpringBean
	MixtureService mixtureService;   
	@SpringBean 
	InventoryService inventoryService;
	@SpringBean
	UserService userService;
	@SpringBean
	ProcessTrackingService processTrackingService;
	@SpringBean
	ProjectService projectService;
	@SpringBean
	ExperimentService experimentService;
	@SpringBean
	ExperimentNotesService experimentNotesService;
	
	ExperimentNotesPage experimentNotesPage = this;
	ExperimentNotesDTO experimentNotesDTO = new ExperimentNotesDTO();
	boolean didOnClose = false;
	boolean openingList = false;
	
	public Map<String, String> batchHighlightMap = new HashMap <String, String> (); // issue 350
	
	// issue 318
	String expAssayStr;
	Map<String, String> isExpandedMap = new HashMap <String, String> (); //issue 318
	Map<String, String> assayShortHandMap = new HashMap <String, String> (); //issue 318
	Map<String, Label> assayLabelMap = new HashMap <String, Label> (); //issue 328
	ExperimentNotesPageForm experimentNotesPageForm ;
	int numNotes = 0;
	
	 int indexx = 0;
	// issue 290
	AjaxLink deleteAjaxLink;
	AjaxLink editAjaxLink;
	
	List <String> listOfExperimentNoteIds = new ArrayList <String> ();
	Label deleteLabel;
	Label editLabel;
	DropDownChoice<String> userNamesDD;
	DropDownChoice<String> experimentDD;
	DropDownChoice<String> assayDescDD;
	DropDownChoice<Integer> batchDD;
	DropDownChoice<String> notesDD;
	DropDownChoice<String> modeDD;
	public GrabPILabelPanelTracking  piDD;
	GrabContactLabelPanelTracking  caDD;
	boolean existsExperimentNotes = false;
	String workPath;
	//AjaxPIField userNameField;        
	
	//add(userNameField = new AjaxPIField("PI"));
	
	AbstractDefaultAjaxBehavior confirmBehavior;
	//String assignedTo ;
	String status ;
	WebMarkupContainer containerNotes;
	WebMarkupContainer containerAliquot;
	List<Compound> parentageList;
	ListView listViewProgressTracking; // issue 61
	ListView listViewWF;

	ExperimentNotesPage ExperimentNotesPage = this;
	EditProcessTrackingDetail editProcessTrackingDetail;
	ProgressTrackingDefaultPage progressTrackingDefaultPage;
	// itemList
	// issue 118
    boolean onHold = true;
    boolean inProgress = true;
    boolean completed = false;
    boolean upComing = true;
    boolean inQueue = true; // issue 262
    boolean allPIs = true;
    boolean allContacts = true;
    boolean finishedExp = false;
    
    
	ProcessTrackingDetailsDTO lptrackingDTO = new ProcessTrackingDetailsDTO();
	ProcessTrackingDetailsDTO gprocessTrackingDetailsDTO = new ProcessTrackingDetailsDTO();
	 
    String wfDescString;
    boolean collapse = false;
    //String expID;
    Boolean existsOnHold = false;
    String callingLink = "";
        
   // String assayDescID;
    ProcessTrackingDetails gPtd;
    Label cLabel ;
    List <ProcessTrackingDetails> glPTD = new ArrayList <ProcessTrackingDetails> ();
    List <ProcessTrackingDetails> glPTDforComments = new ArrayList <ProcessTrackingDetails> ();
    List <ProcessTrackingDetails> glPTDAllExp = new ArrayList <ProcessTrackingDetails> ();
    int indexForDetail = 0;
   
    Map<String, Boolean> collapseMap = new HashMap<String, Boolean> ();
    String gExpAssay;
	boolean initialFirstTime = true;
    List <Object []> expAssayObjs = new ArrayList <Object[]> ();
    Map<String, String> numSampleMap = new HashMap<String, String> ();
    Map<String, String> investigatorAndContactMap = new HashMap<String, String> ();
    Map<String, String> sampleTypeMap = new HashMap<String, String> ();
    Map <String, String> serviceRequestMap =  new HashMap<String, String>();
    AjaxCheckBox inProgCheckBox;
    AjaxCheckBox completedCheckBox;
    AjaxCheckBox inQueueCheckBox;
    AjaxCheckBox onHoldCheckBox;
    AjaxCheckBox upComingCheckBox; // issue 355
    AjaxCheckBox allPIsCheckBox;
    AjaxCheckBox allContactsCheckBox;
    AjaxCheckBox finishedExpCheckBox; //issue 342
    byte [] inputbytes;
    String gJobId = "";
    ProcessTrackingDetails gptd ;
    Map <String, String> commentStringMap =  new HashMap<String, String>();
    WebMarkupContainer tdContactWM;
    WebMarkupContainer tdServiceWM;
    WebMarkupContainer tdSampleType;
    WebMarkupContainer tdDescription ;
    WebMarkupContainer tdAssignedTo ;
    WebMarkupContainer tdDateStarted ;
    WebMarkupContainer tdDateCompleted ;
    WebMarkupContainer tdCommentHeader;
    WebMarkupContainer tddcomments;
    WebMarkupContainer exTitle;
   
    String afterDeleteJobNumber; 
    boolean didDelete = false;
    boolean dropDownHappening = false;
       
    
    DocumentInlineFrame dInLine;
    byte [] theBytes;
    boolean isIFrameVisible = false;
    
    List<Integer> arrayBatchNumber = Arrays.asList(new Integer[] {0, 1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20 });
    List<String> arrayModeStr = Arrays.asList(new String []{"Choose One",  "Positive", "Negative", "IP" });
    List<String> arrayNotesStr = Arrays.asList(new String []{ "Choose One", "Study/Batch information",
    		"Experimental Notes", "Instrument or sample issues"});
    
    
    
    /*
     * 
     *    <td><span wicket:id = "sampleType">Huckleberry Finn</span></td>     
          <td><span wicket:id = "taskdescription">Huckleberry Finn</span></td>
          <td><span wicket:id = "assignedto">Huckleberry Finn</span></td>
		  <td><span wicket:id = "dateStarted">Huckleberry Finn</span></td>
     * 
     * 
     * 
     * 
     * 
     */
    
    AjaxLink lnk;
    AjaxLink lnkButton;
    AjaxButton deleteButton;  
    boolean experimentNotesAlreadyExists = false;
    

    public ExperimentNotesPage( String id) 
		{
		
    	
		add(experimentNotesPageForm = new ExperimentNotesPageForm("experimentNotesPageForm"));
		experimentNotesPageForm.setOutputMarkupId(true);
		}

    
    public class ExperimentNotesPageForm extends Form 
		{	    
    	
    //	setDefaultModel(new CompoundPropertyModel<UserDTO>(user));
    	
    	String expID;
    	int batchId;
    	String assayDescID;
    	String modeStr;
    	String notesStr;
    	//IndicatingAjaxLink saveLink;
    	
    	IndicatingAjaxButton saveLink;
    	IndicatingAjaxLink addNotesLink;
    	IndicatingAjaxButton downloadlink;
        List <String> filenames;
        List <Object[]> filenamesIds;
        List <TextField> notesList = new ArrayList <TextField> ();
        List <TextField> newNotesList = new ArrayList <TextField> ();   

       
        
    	Label saveLabel;
    	
    	
    	public List<String> getFilenames()
			{
	        if (experimentNotes == null)
	        	return null;
	        	
			List<String> fList = experimentNotesService.grabFileNames(experimentNotes.getExperiment().getExpID(), experimentNotes.getAssay().getAssayId(), experimentNotes.getBatchId(), experimentNotes.getInjectionMode(), experimentNotes.getNoteType());
			return fList;
		    }
    	// Leave off here.....
    	
       public List<TextField> getNotesList()   
			{
    	   
    	   
    		notesList = new ArrayList <TextField > ();
    		List <Object []>   objectsOfNotes = experimentNotesService.grabNotes(expID, StringParser.parseId(assayDescID), batchId, modeStr, notesStr);
    		List <String> listofNotes = new ArrayList <String> ();
    		listOfExperimentNoteIds = new ArrayList <String> ();
    		
    		
    		for (Object [] lilObj : objectsOfNotes )
    			{
    			if (lilObj[0] !=  null)
	    			{	
	    			listofNotes.add(lilObj[0].toString());
	    			listOfExperimentNoteIds.add(lilObj[1].toString());  
	    			}
    			}
    			
    	//	List <String> listofNotes =  experimentNotesService.grabNotes(expID, StringParser.parseId(assayDescID), batchId, modeStr, notesStr);
    		if (listofNotes.size() > 0 )
	    		{
	    		for (String lnote: listofNotes)
	    			{
	    			TextField  noteTextField = new TextField ("thenote");       
	    			noteTextField.setOutputMarkupId(true);
	    			
	    			noteTextField.setDefaultModel(Model.of(lnote));
	    			noteTextField.setDefaultModelObject(lnote);    
	    		    
	    			notesList.add(noteTextField);
	    			
	    			
	    			}
	    		
	    		
	    		}
    		
    		updateExistingUpdate(updateInformation);
    		
    		String blankstr = " ";
    		int ii=0;
    		for (TextField lta : newNotesList)
    			{
    			if    (edu.umich.brcf.shared.util.utilpackages.StringUtils.isEmptyOrNull(lta.getDefaultModelObjectAsString()))
	    			{
	    			
	    			lta.setDefaultModel(Model.of(blankstr));    			
	    			lta.setDefaultModelObject(blankstr);
	    			
	    			}
    			String lstring = "new" + ii;
    			
    			listOfExperimentNoteIds.add(lstring);         
    	
    			ii++;
    			}
    		
    		     
    		
    		/////////////
    		notesList.addAll(newNotesList);               
    		  
    	  
    	    indexx = 0;
    		for (TextField ttf: notesList)
				{
    		
    		    String lilExpNotesId = listOfExperimentNoteIds.get(indexx);
    		    
	    		ttf.add(new AjaxEventBehavior("change") {       
	 		         @Override
	 		         protected void onEvent(AjaxRequestTarget target) {
	 		            // some requests..
	 		        	ttf.setDefaultModel(Model.of(ttf.getInput()));   
	 		        	ttf.setDefaultModelObject(ttf.getInput());
	 		        	////////////////////
	 		        	
	 		        ////	if (lilExpNotesId.contains("new"))
	 		        ////		{
	 		        		
	 		        		List <Object[]> tupdateInformation = new ArrayList <Object[]> ();
	 		        		
	 		        		tupdateInformation.addAll(updateDuplicateNew (lilExpNotesId, updateInformation ,ttf.getInput() ));
	 		        		updateInformation = new ArrayList <Object[]> ();
	 		        		updateInformation.addAll(tupdateInformation);
	 		        	////	}
	 		        	//////////////////////
	 		        	
	 		        	updatedNotesList.add(ttf);
	 		        	updateInformation.add(new Object[] {lilExpNotesId,ttf.getInput() });   
	 		           
	 		            }  });
	    		    
	    		
	 		     indexx ++;   	
				}
    		
    		// Leave off here ...
    	     
    		
    		      
	        return notesList;            
			
			} 
    	
    	
    	public void setNotesList(List<TextField> notesList)
			{
			this.notesList = notesList;
			}
    	
    	
    	public List<Object[]> getFilenamesIds()
			{
    		
	        if (experimentNotes == null)
	        	return null;
	      	
	        
			List<Object[]> fList = experimentNotesService.grabFileNamesIds(experimentNotes.getExperiment().getExpID(), experimentNotes.getAssay().getAssayId(), experimentNotes.getBatchId(), experimentNotes.getInjectionMode(), experimentNotes.getNoteType());
			
			return fList;
			}
    	
    	public void setFilenamesIds (List< Object[]> filenamesIds)
    		{
    		this.filenamesIds = filenamesIds;
    		}

		public void setFilenames (List<String> filenames)
			{
			this.filenames= filenames;    
			}
    	
    	
    		
    		
    	     
    	
    	 
    	
    	public String getAssayDescID ()
			{
			return this.assayDescID;
			}    
    	public void setAssayDescID (String assayDescID)
			{
			this.assayDescID = assayDescID;        
			}
     	 public String getExpID ()
   			{
   	    	return this.expID;
   			}
   	    
   	     public void setExpID (String expID)
   			{
   	    	this.expID = expID;
   			}
    
   		
   	 	 public int getBatchId()
			{
	    	return this.batchId;
			}
	    
	     public void setBatchId (int batchId)
			{
	    	this.batchId = batchId;
			}
   	     
		 public String getModeStr()
			{
	    	return this.modeStr;
			}
	    
	     public void setModeStr (String modeStr)
			{
	    	this.modeStr = modeStr;
			}
	     
	     public String getNotestr()
			{
	    	return this.notesStr;
			}
	    
	     public void setNotesStr (String notesStr)
			{
	    	this.notesStr = notesStr;
			}
	
    	public ExperimentNotesPageForm (String id)    
			{	
    		 super(id);
    		 indexForNotes = 0; 
    		 containerNotes = new WebMarkupContainer("divNotes");
    		 add (containerNotes);
    		 containerNotes.setOutputMarkupId(true);
    		 
    		 /////////////////////////////////
    		 
    		 
    		listView = new ListView("filenamesIds",new PropertyModel(this, "filenamesIds")) 
 			{
 			public void populateItem(final ListItem listItem)     
 				{
 				
 				final Object[] fileStr = (Object[]) listItem.getModelObject();	   
 				
 				
				//listItem.add(new Label("fileName", new Model(fileStr)));
				
 				//listItem.add(buildLinkToModalAliquot("viewDeletedAliquots", modal2, detailPanel, (compound.getCid().equals(getCompound().getCid())), null));	
				experimentNotes = experimentNotesService.loadById(fileStr[1].toString());
 				listItem.add(buildLinkToModalFileName("filenamelink", experimentNotes));
 				
 				}
 			};
 			add(listView);
			
    		 /////////////////////////////
 			
 			listViewNotes = new ListView("notesList",new PropertyModel(this, "notesList"))     
	 			{
	 			public void populateItem(final ListItem listItem) 
	 				{
	 				final TextField fileStr = (TextField) listItem.getModelObject();	

	 				listItem.add(fileStr); 
	 				listItem.add(buildDeleteNoteButton("deleteNote", indexForNotes));

	 				indexForNotes++;    
	 	
	 				}
	 			};
	 		 containerNotes.add(listViewNotes);             
    		 add(fileUploadField = new FileUploadField("fileContents", new Model(filesUploaded)) 
    				 );
    		  			   
  			   
  			 fileUploadField.add(new AjaxEventBehavior("change") {

  			    @Override
  			    protected void updateAjaxAttributes(AjaxRequestAttributes attributes)
  			    {
  			        super.updateAjaxAttributes(attributes);

  			        String value = "return {'value': Wicket.$(attrs.c).value}";
  			        attributes.getDynamicExtraParameters().add(value);
  			    }

  			    @Override
  			    protected void onEvent(AjaxRequestTarget target) {
  			        Request request = RequestCycle.get().getRequest();
              
  			       String fname =  request.getRequestParameters().getParameterValue("value").toString();
  			
  			    
  			    }

  			});   
  			   
  			     
  				    
  			 setMultiPart(true);
  			 
    		 fileUploadField.setVisible(true);
    		 fileUploadField.setOutputMarkupId(true);   
    	
    		 //////////////////////////
    		 
    		
    		 
    		 
    		 //////////////////////////
    		 
    	
    		 add(saveLabel = new Label("saveLabel", "Choose experiment and assay to save image" ));
    	
    		 setDefaultModel(new CompoundPropertyModel<ExperimentNotesDTO>(experimentNotesDTO));  
    		 add(saveLink = new  IndicatingAjaxButton ("saveChanges")
    			{
    			@Override
    			public void onSubmit (AjaxRequestTarget target) // issue 464
    				{
    				
    	
    				//target.add(fileUploadField);
    				final FileUpload upload = fileUploadField.getFileUpload();	
    					
    	  
    				   
    				//String myfunc = "myfunc();";
    				//target.appendJavaScript(myfunc);    
    				Experiment experiment = experimentService.loadById(expID);   
    				experimentNotesDTO = (ExperimentNotesDTO) experimentNotesPageForm.getModelObject();
    				     
    				 
    				
    				Assay assay = assayService.loadAssayByID(StringParser.parseId(assayDescID));   
    	    			
    				//experimentNotesDTO.setImgContents2(imgContents2.getMarkup().getMarkupResourceStream().getInputStream().read(inputbytes));
    			    List <String> maxIdList = new ArrayList <String> ();
    			    
    			    maxIdList = experimentNotesService.maxIdExperimentNotes (expID,StringParser.parseId(assayDescID), batchId, modeStr, notesStr);
    			    maxIdList = experimentNotesService.maxIdExperimentNotes (expID,StringParser.parseId(assayDescID), batchId, modeStr, notesStr);
	    	    	if (maxIdList.get(0) !=  null )
	    	    		{
	    	    		experimentNotes = experimentNotesService.loadById(maxIdList.get(0));
		    	    	if (experimentNotes != null)
		    	    		{
		    	    		experimentNotesAlreadyExists = true;   
		    	    		}
	    	    		}
    			    
    			    
    			    
    			    if (upload == null  && !experimentNotesAlreadyExists)
    					{
    					target.appendJavaScript("alert('Please upload a file');");   
    					return;
    					}
    			    if (upload != null && experimentNotesService.filealreadyexists(expID,StringParser.parseId(assayDescID), batchId, modeStr, notesStr,fileUploadField.getFileUpload().getClientFileName()))
    			    	{
    			    	target.appendJavaScript("alert('File already exists');");   
    					return;
    			    	} 
    			   
    			    
    			    if (StringUtils.isNullOrEmpty(expID) )
				    	{
				    	target.appendJavaScript("alert('Please choose an experiment');");   
						return;
				    	}  
    			    if (StringUtils.isNullOrEmpty(assayDescID) || assayDescID.equals("Choose One"))
				    	{
				    	target.appendJavaScript("alert('Please choose an assay');");   
						return;
				    	}  
    			    if (batchId==0)
				    	{
				    	target.appendJavaScript("alert('Please choose a batch ID');");   
						return;
				    	} 
    			    if (StringUtils.isNullOrEmpty(modeStr)  || modeStr.equals("Choose One"))
				    	{
				    	target.appendJavaScript("alert('Please choose a mode');");   
						return;
				    	} 
    			    if (StringUtils.isNullOrEmpty(notesStr) || notesStr.equals("Choose One"))
				    	{
				    	target.appendJavaScript("alert('Please choose a note type');");   
						return;
				    	} 
    			  
    			   // String eid, String aid, int batchId, String mode, String notetype, String filename
    				if (upload != null)       
    				    experimentNotesDTO.setImgContents(upload.getBytes());          
     				
    				experimentNotesDTO.setBatchId(batchId);
    			
    				int indexx = 0;
    				
    				for (TextField tf : updatedNotesList)
						{
						updatedNoteStrings.add (tf.getDefaultModelObjectAsString());						
						}
    				///////////////////////////
    				////////////////////////////
    			
    				
    				    
    				    
    				
    			//    experimentNotesService.saveExperimentNotes(experiment, assay, experimentNotesDTO.getImgContents(), batchId, fileUploadField.getFileUpload().getClientFileName(), modeStr, notesStr);
    			   
    				if (upload == null)
    					experimentNotesService.saveExperimentNotes(experiment, assay, experimentNotesDTO.getImgContents(), batchId, null, modeStr, notesStr, updateInformation);
    				else
    					experimentNotesService.saveExperimentNotes(experiment, assay, experimentNotesDTO.getImgContents(), batchId, fileUploadField.getFileUpload().getClientFileName(), modeStr, notesStr, updateInformation);
    				newNotesList = new ArrayList <TextField> ();
    				
    				//target.add(experimentNotesPage);
    				//target.add(experimentNotesPageForm);                  				
    			  
    				target.appendJavaScript("alert('Image for" + experiment.getExpID() + " " + assay.getAssayId() + " has been saved." + "')");
    				updateInformation = new ArrayList <Object []> ();
    				}       
    			
    				   
    			}); 
    		 
    		//////////////////////////////////////////    
    		 //// leave off here 
    		 /////
    		 
    		 
    		 add(addNotesLink = new IndicatingAjaxLink <Void> ("addNotes")
 			{
 			@Override
 			public void onClick(AjaxRequestTarget target) // issue 464
 				{
 				indexForNotes = 0;
 				TextField thenewnote = new TextField("thenote");
 				
 				String blankstr = " ";
 				
    			thenewnote.setDefaultModel(Model.of(blankstr));
    			
    			thenewnote.setDefaultModelObject(blankstr);

 				////////////////////////////////////////////
 				thenewnote.add(new AjaxEventBehavior("change") {       
 	 		        @Override
 	 		        protected void onEvent(AjaxRequestTarget target) {
 	 		            // some requests..
 	 		        	    
 	 		        	thenewnote.setDefaultModel(Model.of(thenewnote.getInput()));
 	 		        	thenewnote.setDefaultModelObject(thenewnote.getInput());   
 	 		           
 	 		        }  }); 
 				   
 			
 				
 				
 				///////////////////////////////////////////   
 				
 				
 				
 				
 				
 				
 				
 			
 				
 				thenewnote.add(buildStandardFormComponentUpdateBehavior("click", "updateNote"));
 			 	//experimentDD.add(buildStandardFormComponentUpdateBehavior("change", "updateExperiment"));
 				
 			
 				numNotes = 0;
 			
 				thenewnote.setOutputMarkupId(true);
 			
 				
 				int index = 0;
 				
 				target.add(containerNotes);
 				index = 0;

 				newNotesList.add(thenewnote);
    
 				}   
 			
 				   
 			});      
    		 
    		 
    		 
    	   ///////////////////////////////////////////	 
    		 
    	    ModalWindow modal2= new ModalWindow("modal2");   
 			modal2.setInitialWidth(1000);
 	        modal2.setInitialHeight(600);
 	        modal2.setWidthUnit("em");
 	        modal2.setHeightUnit("em");           

 	        add(modal2);       
 	        
 	        add(experimentDD = buildExperimentDropDown("experimentDropDown"));	
 	        add(assayDescDD = buildAssayDescDropDown("assayDescDropDown")); 	
 	        add(batchDD = buildBatchDropdown("batchDropDown"));     
 	        add(modeDD = buildModeDropdown("modeDropDown")); 
 	        add(notesDD = buildNotesDropdown("notesDropDown")); 
 	        add (imgContents= new WebMarkupContainer ("imgContents" ));
 	    	
 	      
 	     workPath = System.getProperty("catalina.base") + "/work/" ;
 	      
 	     File file =  new File(workPath + "blank.png");   
 	     try {
			file.createNewFile();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

         // JAK 170 create resource stream for iframe
         IResourceStream resourceStreamM = new FileResourceStream(
 				new org.apache.wicket.util.file.File(file));    
 		 try 
 		     {
 			 resourceStreamM.close();    				
 			 } 
 		 catch (IOException e) 
 		     {
 				// TODO Auto-generated catch block
 			 e.printStackTrace();    
 			 }	
 		 
 		////////////////////////
 		 
 		 
 		//isIFrameVisible  
  	    add (diviframe =  new WebMarkupContainer ("diviframe")
 		   {
  	    	
 		   });
 		 
 		 diviframe.setOutputMarkupId(true);     
 		 //////////////////////////
 	
 		 
 		// JAK issue 170 add in IFrame for display of pdf files
		dInLine =new DocumentInlineFrame("test12345678910124567",  resourceStreamM)     
				{
		  
				
				}    
				;    
		dInLine.setEnabled(true);
		 ByteArrayOutputStream baos = new ByteArrayOutputStream();
	//	 dInLine.setVisible(false);
		 diviframe.add(dInLine);

		 dInLine.setOutputMarkupId(true);
		 try {
				resourceStreamM.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		 
		 
		 try {
				resourceStreamM.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

 	      ////////////////////////////////////
 	      imgContents.setOutputMarkupId(true);
 	      
 	       /////////////////////
 	       
 	      imgContents.add(new AjaxEventBehavior("input") {       
	        @Override
	        protected void onEvent(AjaxRequestTarget target) {
	    
	        	   
	        	
	          String htmlInstructions = "  document.getElementById('input2').innerHTML= document.getElementById('input1').innerHTML" ;  
	          target.appendJavaScript(htmlInstructions);    
	     
	           inputbytes = (byte []) imgContents.getDefaultModelObject();
	      
	        }   
		});   
 	      
 	     imgContents.add(new AjaxEventBehavior("click") {       
 	        @Override
 	        protected void onEvent(AjaxRequestTarget target) {
 	            // some requests..
 	   
 	        	
 	        	
 	           inputbytes = (byte []) imgContents.getDefaultModelObject();
 	           
 	        }
 		});   
 	       
 	       
 	       
 	       /////////////////////
 	   	experimentDD.add(buildStandardFormComponentUpdateBehavior("change", "updateExperiment"));
		assayDescDD.add(buildStandardFormComponentUpdateBehavior("change", "updateAssayDesc"));
	    batchDD.add(buildStandardFormComponentUpdateBehavior("change", "updateBatch"));  
	    modeDD.add(buildStandardFormComponentUpdateBehavior("change", "updateMode"));      
	    notesDD.add(buildStandardFormComponentUpdateBehavior("change", "updateNotes"));     
 	    	add( new AjaxLink<Void>("close")
 				{
 				public void onClick(AjaxRequestTarget target)
 					{ 
 					modal2.close(target);          
 					}   
 				});	

			    
		 	}	
    	 
  ///////////////////////////////////////////
    	
    
    	 public DropDownChoice buildBatchDropdown(String id)
	  		{
	  	
	  		batchDD =  new DropDownChoice<Integer>(id, new PropertyModel(this, "batchId" ), new ArrayList <Integer> ())
	  				{				
	  				};							
	  	    batchDD.setChoices (arrayBatchNumber)	;
	  		return batchDD;		
	  		}
    	 
    	
 //////////////////////////////////////////////   
    	 
 ////////////////
    	 /////////////////////////////////////////////////
    	 
    	 
    	 
    		private IndicatingAjaxLink <Void> buildDeleteNoteButton(String id, int indexx)
    	    {
    	    final IndicatingAjaxLink <Void> lnk  =  new IndicatingAjaxLink <Void> ("deleteNote")
    		    {
    		    @Override
    		   public void onClick(AjaxRequestTarget target)        
    			    {
    		    	
    		     	int lindex = 0;
    		    	int indexToRemove = 0;
    		    	String thenotetext = notesList.get(indexx).getDefaultModelObjectAsString();       	
		            List <TextField> tempNewNotesList = new ArrayList <TextField> ();    
		            
		            if ( listOfExperimentNoteIds.get(indexx).toString().contains("new"))	
	            		{
		            	tempNewNotesList.addAll(newNotesList);
	    		        for (TextField ltxt : newNotesList)
		            		{
	    		        	if (ltxt.getDefaultModelObjectAsString().equals(thenotetext))
		            			{
	    		        		tempNewNotesList.remove(lindex);
	    		        		lindex--;

		            			}
	    		        	lindex++;
		            		}
	            	    
            
	    		         newNotesList = new ArrayList <TextField> ();
	    		         newNotesList.addAll(tempNewNotesList); 
	            		}
		            else
		            	experimentNotesService.deleteExperimentNote(listOfExperimentNoteIds.get(indexx));
		            List <Object [] > tempupdateInformation  = new ArrayList <Object []> ();
		            tempupdateInformation.addAll(updateInformation);
		            int ii = 0;
		            int iii = 0;
		            for (Object[] lobj  : updateInformation)
		            	{
		            	
		            	if (updateInformation.get(iii)[1].toString().equals(thenotetext))
		            		{
		            		tempupdateInformation.remove(ii);
		            		ii--;
		            		}
		            	ii++;       
		            	iii++;
		            	}
		            
		            updateInformation  = new ArrayList <Object []> ();      
		            updateInformation .addAll(tempupdateInformation);    
		            indexForNotes = 0;
		            
    		        target.add(containerNotes);                   
    	                                   
    	                
    			    }				    
    		    };
    		    
    	     String confirmMsg = "Are you sure that you would like to remove this note from this experiment?";
        	lnk.add(new AttributeModifier("onclick", "return confirm('" + confirmMsg + "');" ));	    
    	    return lnk;	
    	    }
    		
    		
    	////////////////////////////////////////////////
    		
    		
    	
    		
    		
    		
    	 
    	 ////////////////////////////////////////////////
    	 
    	 ////////////////////////////////////////////////
    	 
         public DropDownChoice buildModeDropdown(String id)
	  		{
	  	
	  	    modeDD =  new DropDownChoice<String>(id, new PropertyModel(this, "modeStr" ), new ArrayList <String> ())
	  				{				
	  				};							
	  	    modeDD.setChoices (arrayModeStr)	;
	  		return modeDD;		
	  		} 	    
         
         
         public DropDownChoice buildNotesDropdown(String id)
	  		{
	  	
	  	    notesDD =  new DropDownChoice<String>(id, new PropertyModel(this, "notesStr" ), new ArrayList <String> ())
	  				{				
	  				};							
	  	    notesDD.setChoices (arrayNotesStr)	;
	  		return notesDD;		
	  		} 
    	 
    	 
          	 
 /////////////
    	

    	 public DropDownChoice buildExperimentDropDown( String id)
	  		{
	  		List <String> expList = new ArrayList <String> ();
	  		expList.add("All Experiments");
	  		expList.addAll(processTrackingService.loadAllAssignedExperiments());
	  		experimentDD =  new DropDownChoice<String>(id, new PropertyModel(this, "expID" ), new ArrayList <String> ())
	  				{				
	  				};							
	  	    experimentDD.setChoices (expList)	;   
	  		return experimentDD;		
	  		}
    	 
    	 
    	 public DropDownChoice buildAssayDescDropDown( String id)
			{	
			 List <String> assayList = new ArrayList <String> ();
				assayList.add("All Assays");
				assayList.addAll(processTrackingService.allAssayNamesForExpIdInTracking(expID, false));
			assayDescDD =  new DropDownChoice<String>(id, new PropertyModel(this, "assayDescID" ), new ArrayList <String> ())
					{				
					};		
					assayDescDD.setChoices (processTrackingService.allAssayNamesForExpIdInTracking(expID, false))	;						
			return assayDescDD;			
			}	
    	 /////////////////////////////////////////////
    	 
    	 
    		private AjaxFormComponentUpdatingBehavior buildStandardFormComponentUpdateBehavior(String event,  String response)
    		{
    		return new AjaxFormComponentUpdatingBehavior(event)
    	        {
    		    @Override
    		    protected void onUpdate(AjaxRequestTarget target)
    		    	{
    		    	List<String> newAliquotList = new ArrayList<String>();
    		    	// issue 290
    		    	// issue 292
    		    	
    		    	switch (response)
    		        	{		    	   
    		    	    case "updateMode" :
    		    	    	experimentNotesAlreadyExists = false;
    		    	    	notesStr = "";
    		    	    	refreshSelection(target, "mode");
    		    	        break;
    		    	    case "updateNote" :
    		    	    	experimentNotesAlreadyExists = false;    		    	        
    		    	        break;       
    		    	    case "updateBatch" :
    		    	    	experimentNotesAlreadyExists = false;
    		    	    	modeStr = "";
    		    	    	notesStr = "";
    		    	    	refreshSelection(target, "batch");
    		    	        break;    
    		    	    case "updateExperiment" :            
    		    	    	assayDescID = null; // issue 290    
    		    	    	indexForNotes = 0;
    		    	    	// issue 333
    		    	    	// issue 333
    		    	    	experimentNotesAlreadyExists = false;
    				    	if (expID == null || expID.contentEquals("All Experiments"))    
    				    		expID = null;          
     
    				    	
    		    	    	newAliquotList.add("Choose One"); 
    		    	    	newAliquotList.add("All Assays");
    		    	    	// issue 287
    		    	    	newAliquotList.addAll(processTrackingService.allAssayNamesForExpIdInTracking(expID, false));
    		    	    	//assayDescDD.setChoices (processTrackingService.allAssayNamesForExpIdInTracking(expID, false));
    		    	    	assayDescDD.setChoices (newAliquotList);
    		    	    	assayDescID = " " ;
    		    	    	modeStr = "";
    		    	    	notesStr = "";
    		    	    	batchId = 0;
    		    	    	setFilenamesIds(new ArrayList <Object[]> ());
    		    	    	setNotesList(new ArrayList <TextField> ());
    		    	    	
    		    	    	String jscriptstrt =  " document.getElementById('thefilesid').style.display = 'none'; ";
    		    	    	target.appendJavaScript(jscriptstrt);
    		    	    	
    		    	    	
    		    	    	target.add(containerNotes);
    		    	    	//////////////////////
    		    	    	
    		    	        String jscriptstr =  " document.getElementById('divid').style.display = 'none'; document.getElementById('inputrow').style.display = 'block'; document.getElementById('input1').style.display = 'block'; document.getElementById('input1').innerHTML = 'Paste Image';";
		    	            target.appendJavaScript(jscriptstr);
		    	    		  
  		    	    		imgContents.add(AttributeModifier.append("src", workPath + ""));    
  		    	    		String jscriptButton  = "   document.getElementById('savechangesbutton').value = 'Save Image'; document.getElementById('saveLabelId').innerHTML = 'Create Image';";
  		    	    		target.appendJavaScript(jscriptButton);

    		    	    	target.add(imgContents);   		    	    	
    		    	    	
    		    	    	///////////////////////
    		    	    	target.add(assayDescDD);
    		    	    	target.add(modeDD);
    		    	    	target.add(notesDD);
    		    	    	target.add(batchDD);
    		    	    	
    		    	    //	target.add(experimentNotesPage);   
    		    	    	
    		    	    	break;
    		    	    	
    		    	    case "updateAssayDesc" :
    		    	    	experimentNotesAlreadyExists = false;
    		    	    	modeStr = "";
    		    	    	notesStr = "";
    		    	    	batchId = 0;
    		    	    	refreshSelection(target, "assay");
    		    	    	break;
    		    	    case "updateNotes" :
    		    	    	// issue 333
    		    	    	// issue 292
    		    	    	/*completed = false;
    	    	    		onHold = true;
    	    	    		inProgress = true;
    	    	    		inQueue = true;*/
    		    	    
    		    	    	if (StringUtils.isNullOrEmpty(expID)  || expID.length() <=1 )
    		    	    	    {
    		    	    		target.appendJavaScript("alert('please enter in an experiment');");
    		    	    		notesStr= "";
    		    	    		target.add (experimentDD);

    		    	    	    return;
    		    	    	
    		    	    	    }
    		    	    	
    		    	    	if (StringUtils.isNullOrEmpty(assayDescID) || assayDescID.length() <=1  )
			    	    	    {

			    	    		target.appendJavaScript("alert('please enter in an assay');");
			    	    		
			    	    		notesStr= "";
			    	    		target.add (assayDescDD);
			    	    		return;
			    	    	    }
    		    	    	
    		    	    	if (batchId == 0 )
			    	    	    {
			    	    		target.appendJavaScript("alert('please choose a batch ');");
			    	    		
			    	    		target.add (batchDD);
			    	    		notesStr= "";
			    	    		return;
			    	    	    }
    		    	    	
    		    	     	if (StringUtils.isNullOrEmpty(modeStr) || modeStr.length() <=1  )
			    	    	    {
			    	    		target.appendJavaScript("alert('please enter in a mode ');");
			    	    		notesStr= "";
			    	    		target.add (modeDD);
			    	    		return;
			    	    	    }
    		    	     	String jscriptstrt2 =  " document.getElementById('thefilesid').style.display = 'block'; ";
    		    	    	target.appendJavaScript(jscriptstrt2);
    		    	    	experimentNotesAlreadyExists = false;
    		    	    	////////
    		    	    	isIFrameVisible = false;
    		    	    	//ExperimentNotesPK experimentNotesPk = ExperimentNotesPK.instance(experimentService.loadById(expID), assayService.loadAssayByID(  StringParser.parseId(assayDescID)  ), batchId);
    		    	    	List <String> maxIdList  = new ArrayList <String> ();
    		    	    	maxIdList = experimentNotesService.maxIdExperimentNotes (expID,StringParser.parseId(assayDescID), batchId, modeStr, notesStr);
    		    	    	
    		    	    	if (maxIdList.get(0) !=  null )
    		    	    		{
    		    	    		experimentNotes = experimentNotesService.loadById(maxIdList.get(0));
        		    	    	
        		    	    	workPath = System.getProperty("catalina.base") + "/work/" ;
        		    	  	
        		    	    	if (experimentNotes != null)
        		    	    		{
        		    	    		experimentNotesAlreadyExists = true;
        		    	    		
        		    	    	//	dInLine.setVisible(true);
        		    	    		isIFrameVisible = true;
        		    	    		experimentNotesService.writeToOutputStreamdoc (experimentNotes, workPath);
        		    	    	// PUT BACK	imgContents.add(AttributeModifier.append("src", workPath + "icecreamsep19.png"));
        		    	    		
        		    	    		experimentNotesDTO.setImgContents(experimentNotes.getimgContents());
        
        		    	    		target.add(imgContents);
        		    	    		//target.add(dInLine);
        		    	    		  // PUT BACK File file =  new File(workPath + "icecreamsep19.png");   
        		    	    	//	PUT BACK File file =  new File(workPath + "icecreamsep19.pdf"); 
        		    	    		File file =  null;
        		    	    		String lFileName = "";
        		    	    		
        		    					
        		    	    		List <String> lFileNames = experimentNotesService.grabFileNames(expID, StringParser.parseId(assayDescID), batchId, modeStr, notesStr);
        		    	    		lFileName = lFileNames.get(0);
        		    	    		    		    	    		

        		    	    		if (edu.umich.brcf.shared.util.utilpackages.StringUtils.isNullOrEmpty(lFileName))
        		    	    			file =  new File(workPath + "defaultFileName.png"); 
        		    	    			
        		    	    		else
        		    	    			file =  new File(workPath + lFileName);     
                                 
        		    	    		
        		    	    				
        		    	    	         // JAK 170 create resource stream for iframe
        		    	    	    IResourceStream resourceStreamM = new FileResourceStream(
        		    	    	 				new org.apache.wicket.util.file.File(file));
        		    	    	 		 try 
        		    	    	 		     {
        		    	    	 			 resourceStreamM.close();    				
        		    	    	 			 } 
        		    	    	 		 catch (IOException e) 
        		    	    	 		     {
        		    	    	 				// TODO Auto-generated catch block
        		    	    	 			 e.printStackTrace();
        		    	    	 			 }	
        		    	    	 		// JAK issue 170 add in IFrame for display of pdf files
        		    	    			dInLine =new DocumentInlineFrame("test12345678910124567",  resourceStreamM) ;
        		    	    			 try {
        		    	    					resourceStreamM.close();
        		    	    				} catch (IOException e) {
        		    	    					// TODO Auto-generated catch block
        		    	    					e.printStackTrace();
        		    	    				}
        		    	    			 
        		    	    			 try {
        		    	    					resourceStreamM.close();
        		    	    				} catch (IOException e) {
        		    	    					// TODO Auto-generated catch block
        		    	    					e.printStackTrace();
        		    	    				}
        		    	    		    diviframe.replace(dInLine);
        		    	    		    jscriptstr =  " document.getElementById('divid').style.display = 'block';  document.getElementById('inputrow').style.display = 'none';  document.getElementById('input1').style.display = 'none';";
        		    	    		    target.appendJavaScript(jscriptstr);
        		    	    		    
        		    	    		    target.add(dInLine);
        		    	    		    target.add(diviframe);  
        		    	    		    jscriptButton  = "  document.getElementById('savechangesbutton').value = 'Save Image'; document.getElementById('saveLabelId').innerHTML= 'Edit Image'; ";
        		    	    		    target.appendJavaScript(jscriptButton);
        		    	    		    target.add(experimentNotesPageForm);         
        		    	    		}   
    		    	    		 }
        		    	    	else 
        		    	    	    {
        		    	    		refreshSelection(target, "notes");
        		    	    	    jscriptstr =  " document.getElementById('divid').style.display = 'none'; document.getElementById('inputrow').style.display = 'block'; document.getElementById('input1').style.display = 'block';";
      		    	    		    target.appendJavaScript(jscriptstr);
      		    	    		  
        		    	    		imgContents.add(AttributeModifier.append("src", workPath + ""));    
        		    	    		jscriptButton  = "   document.getElementById('savechangesbutton').value = 'Save Image'; document.getElementById('saveLabelId').innerHTML = 'Create Image';";
        		    	    		target.appendJavaScript(jscriptButton);
        		    	    		
        		    	    	    }
    		    	    		     
    		    	    		     
    		    	    	
    		    	    //////////	        
    		    	    	
    		    	    	
    		    	    	
    		    	    	if (!StringUtils.isNullOrEmpty (expID))      
    		    	    		newAliquotList.add("All Assays");
    		    	    	newAliquotList.addAll(processTrackingService.allAssayNamesForExpIdInTracking(expID, false)  );		    	      	    	
    						assayDescDD.setChoices (newAliquotList);	
    						String parsedAssayId = StringParser.parseId(assayDescID);
    					
    						 if (assayDescID.equals("All Assays"))
    		    	    		{	
    		    	    		assayDescID = null;
    		    	    		target.add(assayDescDD);   
    		    	    		}    
    					
    						target.add(assayDescDD);
     		    	    	//target.add(experimentNotesPage);
    						newNotesList = new ArrayList <TextField> ();
    						break;
    						
    		    	  
    		    	    case "updateImg" :         
    		    	    	break;
    		    	    }
    		    	}
    		    };
    		}
    	 
    	 ///////////////////////////////////////////
    		
    		
    		private AjaxLink buildLinkToModalFileName(final String linkID, ExperimentNotes experimentNotes ) 
    		{
    		// issue 39
    		AjaxLink aFileLink ;
    		aFileLink =  new AjaxLink <Void>(linkID)
    			{
    			
    			@Override
    			public void onClick(AjaxRequestTarget target)
    				{	
    				
    				////////////////////////////
    				
    				
    				
    				
    				
    				
    				workPath = System.getProperty("catalina.base") + "/work/" ;
    				experimentNotesService.writeToOutputStreamdoc (experimentNotes, workPath);
    				
    				////////////////////
    				
    				
    				File file =  null;
    	    		if (edu.umich.brcf.shared.util.utilpackages.StringUtils.isNullOrEmpty(experimentNotes.getFileName()))
    	    			file =  new File(workPath + "defaultFileName.png"); 
    	    		else
    	    			file =  new File(workPath + experimentNotes.getFileName()); 

    				
    			
    				
    				////////////////////
    			    file =  new File(workPath + experimentNotes.getFileName()); 
    				
	    	         // JAK 170 create resource stream for iframe
	    	         IResourceStream resourceStreamM = new FileResourceStream(
	    	 				new org.apache.wicket.util.file.File(file));
	    	 		 try 
	    	 		     {
	    	 			 resourceStreamM.close();    				
	    	 			 } 
	    	 		 catch (IOException e) 
	    	 		     {
	    	 				// TODO Auto-generated catch block
	    	 			 e.printStackTrace();
	    	 			 }	
	    	 		// JAK issue 170 add in IFrame for display of pdf files
	    			dInLine =new DocumentInlineFrame("test12345678910124567",  resourceStreamM) ;
	    			 try {
	    					resourceStreamM.close();
	    				} catch (IOException e) {
	    					// TODO Auto-generated catch block
	    					e.printStackTrace();
	    				}
	    			 
	    			 try {
	    					resourceStreamM.close();
	    				} catch (IOException e) {
	    					// TODO Auto-generated catch block
	    					e.printStackTrace();
	    				}
	    		    diviframe.replace(dInLine);
	    		    String jscriptstr =  " document.getElementById('divid').style.display = 'block';document.getElementById('inputrow').style.display = 'none';  document.getElementById('input1').style.display = 'none';";
	    		    target.appendJavaScript(jscriptstr);
	    		    target.add(dInLine);
	    		    target.add(diviframe);  
	    		    String jscriptButton  = "  document.getElementById('savechangesbutton').value = 'Save Image'; document.getElementById('saveLabelId').innerHTML= 'Edit Image'; ";
	    		    target.appendJavaScript(jscriptButton);
	    		  ////  target.add(experimentNotesPageForm);     
    				
    				
    				
    				/////////////////////////////
    				}
    			};
    		if (experimentNotes == null	)
    			return null; 
    		else 
    			{
    			if (linkID.equals("filenamelink"))
    				{
    				aFileLink.add(new Label("filename", experimentNotes.getFileName()));
    				
    				}
    			}
    			return aFileLink;
    		}   		
    		
    		
    		
    	  private void updateExistingUpdate (List <Object[]> updateinformation)
    	  		{
    		    for (int ii = 0; ii<updateInformation.size(); ii++)
    		    	{
    		    	
    		    	if (!updateInformation.get(ii)[0].toString().contains("new"))
    		    		{
    		    		int iindex = 0;
    		    		for (TextField tt : notesList)    		    			
    		    			{
    		    			if  (listOfExperimentNoteIds.get(iindex).equals(updateInformation.get(ii)[0].toString()))
    		    				{
    		    				tt.setDefaultModelObject(updateInformation.get(ii)[1].toString());
    		    			
    		    				}
    		    			iindex++;
    		    			}
    		    		}
    		    	}

    	  		}
    		
    		
    		
    	   private List <Object[]> updateDuplicateNew (String newkey, List <Object[]> updateinformation, String theinput )
    	   
    	   		{
    		    List <Object []> tUpdateInformation = new ArrayList <Object []> ();
    		    tUpdateInformation.addAll(updateInformation);
    		    int iitmp = 0;
    		    
    		    for (int ii = 0; ii<updateInformation.size(); ii++)
    		    	{
    		    	
    		    	if (updateInformation.get(ii)[0].equals(newkey) && !updateInformation.get(ii)[1].equals(theinput))
    		    		{
    		    		tUpdateInformation.get(ii)[1] = theinput ;
    		    	
    		    		}
    		   
    		    	}
    		    
    		    return tUpdateInformation;        
    	   		}
    		
    		
    		private void refreshSelection(AjaxRequestTarget target, String strUpdated)
    			{
    			///////////////////////////////////
    			
    			if (strUpdated.equals("mode"))
    				{
    			    notesStr = "";
    				}
    			else if (strUpdated.equals("batch"))
    				{
    			    modeStr = "";
   				    notesStr = "";
   					}
    			
    			else if (strUpdated.equals("assay"))
    				{
    				batchId = 0;
    				modeStr = "";
     				notesStr = "";	
    				}
    			else if (strUpdated.equals("experiment"))
					{
    				batchId = 0;
    				modeStr = "";
    				notesStr = "";	
    				assayDescID = "";
					}
    			
    	    	setFilenamesIds(new ArrayList <Object[]> ());
    	    	setNotesList(new ArrayList <TextField> ());
    	    	
    	    	String jscriptstrt =  " document.getElementById('thefilesid').style.display = 'none'; ";
    	    	target.appendJavaScript(jscriptstrt);
    	    	
    	    	
    	    	target.add(containerNotes);
    	    	//////////////////////
    	    	
    	        String jscriptstr =  " document.getElementById('divid').style.display = 'none'; document.getElementById('inputrow').style.display = 'block'; document.getElementById('input1').style.display = 'block';  document.getElementById('input1').innerHTML = 'Paste Image';   ";
	            target.appendJavaScript(jscriptstr);
	    		  
  	    		imgContents.add(AttributeModifier.append("src", workPath + ""));    
  	    		String jscriptButton  = "   document.getElementById('savechangesbutton').value = 'Save Image'; document.getElementById('saveLabelId').innerHTML = 'Create Image';";
  	    		target.appendJavaScript(jscriptButton);

    	    	
    	    	    
    	    	
    	    	///////////////////////
    	    	target.add(assayDescDD);
    	    	target.add(modeDD);
    	    	target.add(notesDD);
    	    	target.add(batchDD);
    			
    			
    			///////////////////////////////////
    			}
    		
    		
    		
    		
    		
    	 
    	 ///////////////////////////////////////////////////////////////////////////////
		}
	}
