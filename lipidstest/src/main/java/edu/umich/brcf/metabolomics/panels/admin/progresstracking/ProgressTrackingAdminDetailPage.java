/*********************************
 * 
 * Created by Julie Keros Dec 1 2020
 */
package edu.umich.brcf.metabolomics.panels.admin.progresstracking;

import org.apache.wicket.Application;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;   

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
import org.apache.wicket.ajax.form.AjaxFormSubmitBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.ajax.markup.html.form.AjaxCheckBox;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.extensions.ajax.markup.html.autocomplete.AutoCompleteTextField;       
import org.apache.wicket.extensions.ajax.markup.html.modal.ModalWindow;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.OnDomReadyHeaderItem;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.DropDownChoice;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.request.Request;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.string.AppendingStringBuffer;
import org.apache.wicket.util.string.Strings;
import org.apache.wicket.validation.validator.StringValidator;

import com.googlecode.wicket.jquery.core.JQueryBehavior;
import com.googlecode.wicket.jquery.core.Options;
import com.googlecode.wicket.jquery.ui.widget.dialog.DialogButton;
import com.mysql.jdbc.StringUtils;

import edu.umich.brcf.metabolomics.layers.domain.Compound;
import edu.umich.brcf.metabolomics.layers.domain.GenusSpecies;
import edu.umich.brcf.metabolomics.layers.service.CompoundService;
import edu.umich.brcf.metabolomics.layers.service.GenusSpeciesService;
import edu.umich.brcf.metabolomics.layers.service.InventoryService;
import edu.umich.brcf.metabolomics.panels.admin.progresstracking.ProgressTrackingDefaultPage.ProgressTrackingDefaultForm;
import edu.umich.brcf.metabolomics.panels.admin.sample_submission.SampleSubmissionLookupPage.SampleSubmissionLookupForm;
import edu.umich.brcf.metabolomics.panels.lims.mixtures.MixtureInfo;
import edu.umich.brcf.metabolomics.panels.lims.project.ProjectDetail2;
import edu.umich.brcf.shared.layers.domain.Experiment;
import edu.umich.brcf.shared.layers.domain.ProcessTracking;
import edu.umich.brcf.shared.layers.domain.ProcessTrackingDetails;
import edu.umich.brcf.shared.layers.domain.Project;
import edu.umich.brcf.shared.layers.domain.SampleType;
import edu.umich.brcf.shared.layers.domain.Workflow;
import edu.umich.brcf.shared.layers.dto.ProcessTrackingDetailsDTO;
import edu.umich.brcf.shared.layers.service.AliquotService;
import edu.umich.brcf.shared.layers.service.AssayService;
import edu.umich.brcf.shared.layers.service.ExperimentService;
import edu.umich.brcf.shared.layers.service.MixtureService;
import edu.umich.brcf.shared.layers.service.ProcessTrackingService;
import edu.umich.brcf.shared.layers.service.ProjectService;
import edu.umich.brcf.shared.layers.service.SampleTypeService;
import edu.umich.brcf.shared.layers.service.UserService;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabContactLabelPanelTracking;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabPILabelPanel;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabPILabelPanelTracking;
import edu.umich.brcf.shared.util.StringParser;
import edu.umich.brcf.shared.util.comparator.ProgressTrackDetailsComparator;
import edu.umich.brcf.shared.util.utilpackages.ListUtils;
import edu.umich.brcf.shared.util.widgets.AjaxPIField;
import org.apache.wicket.markup.MarkupCache;
import org.apache.wicket.markup.MarkupStream;

public class ProgressTrackingAdminDetailPage extends WebPage
	{   
	     
	@SpringBean
	CompoundService compoundService;                    
	AjaxLink lnkResetAssignTo;    
	
	String gdateOnHoldString;
	String gdateCompletedString;                      
	        
	// issue 61   
	@SpringBean 
	AliquotService aliquotService;           
	@SpringBean
	GenusSpeciesService gsService;    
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
	SampleTypeService sampleTypeService;
	
	Label genusLabel;
	Label sampleTypeLabel;
	
	Map <String, String> assignedToMap = new HashMap <String, String> ();
	
	boolean didOnClose = false;
	boolean openingList = false;   
	
	public Map<String, String> batchHighlightMap = new HashMap <String, String> (); // issue 350
	
	// issue 318
	String expAssayStr;
	Map<String, String> isExpandedMap = new HashMap <String, String> (); //issue 318
	Map<String, String> assayShortHandMap = new HashMap <String, String> (); //issue 318
	Map<String, Label> assayLabelMap = new HashMap <String, Label> (); //issue 328
	ProgressTrackingAdminDetailPageForm progressTrackingAdminDetailPageForm ;
	
	// issue 290
	AjaxLink deleteAjaxLink;
	AjaxLink editAjaxLink;
	Label deleteLabel;
	Label editLabel;
	DropDownChoice<String> userNamesDD;
	DropDownChoice<String> experimentDD;
	DropDownChoice<String> assayDescDD;
	public GrabPILabelPanelTracking  piDD;
	GrabContactLabelPanelTracking  caDD;   
	
	
	//AjaxPIField userNameField;        
	
	//add(userNameField = new AjaxPIField("PI"));
	
	AbstractDefaultAjaxBehavior confirmBehavior;
	//String assignedTo ;
	String status ;
	WebMarkupContainer container;
	WebMarkupContainer containerAliquot;
	// issue 394
	WebMarkupContainer tbody;
	
	List<Compound> parentageList;
	ListView listViewProgressTracking; // issue 61
	ListView listViewWF;
	boolean removeOldName = false;

	ProgressTrackingAdminDetailPage progressTrackingAdminDetailPage = this;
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
    Map<String, String> genusMap = new HashMap<String, String> ();
    Map <String, String> serviceRequestMap =  new HashMap<String, String>();
    AjaxCheckBox inProgCheckBox;
    AjaxCheckBox completedCheckBox;
    AjaxCheckBox inQueueCheckBox;
    AjaxCheckBox onHoldCheckBox;
    AjaxCheckBox upComingCheckBox; // issue 355
    AjaxCheckBox allPIsCheckBox;
    AjaxCheckBox allContactsCheckBox;
    AjaxCheckBox finishedExpCheckBox; //issue 342
    
    String gJobId = "";
    ProcessTrackingDetails gptd ;
    Map <String, String> commentStringMap =  new HashMap<String, String>();
    WebMarkupContainer tdContactWM;
    WebMarkupContainer tdServiceWM;
    WebMarkupContainer tdSampleType;
    WebMarkupContainer tdgenus;
    WebMarkupContainer tdDescription ;
    WebMarkupContainer tdAssignedTo ;
    WebMarkupContainer tdDateStarted ;
    WebMarkupContainer tdDateCompleted ;
    WebMarkupContainer tdCommentHeader;
    WebMarkupContainer tddcomments;
    WebMarkupContainer exTitle;
    String listItemPicked ="";
    String afterDeleteJobNumber; 
    boolean didDelete = false;
    boolean dropDownHappening = false;
    
    List <ProcessTrackingDetails> glPTDBeforest = new ArrayList <ProcessTrackingDetails> ();
    
    List <ProcessTrackingDetails> glPTDBeforegenus = new ArrayList <ProcessTrackingDetails> ();
    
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

    public ProgressTrackingAdminDetailPage(final String id)       
		{
		
    	assignedToMap = processTrackingService.populateAssignedToFullNameMap();
		add(progressTrackingAdminDetailPageForm = new ProgressTrackingAdminDetailPageForm("progressTrackingAdminDetailPageForm"));
		}

    
    public final class ProgressTrackingAdminDetailPageForm extends Form        
		{	    
    	    
    	String assignedTo ;                    
    	         
    
    	EditProcessTrackingDetailDialog editProcessTrackingDetailDialog;
    	public List <ProcessTrackingDetails> getTrackingListForExpAssay ()
			{        	  
			List <ProcessTrackingDetails> ptListCriteria  = new ArrayList <ProcessTrackingDetails> ();
			List <ProcessTrackingDetails> ptListExpAssayWk  = new ArrayList <ProcessTrackingDetails> ();
			return glPTD;
			}
    	String expID;
    	String assayDescID;     
    	    
    	         
    	   @Override
    	public void onBeforeRender()
    		{
    		   
    		   try {
    	    super.onBeforeRender();
    	  
    	    /// definitely
    	/*    String lilScript;
    	    lilScript = "var elemm = " + "document.getElementById('" + gExpAssay + "');"   + "document.getElementById('scrollContainer').style.overflow = \"hidden\";";
	    	Optional<AjaxRequestTarget> targetOptional = RequestCycle.get().find(AjaxRequestTarget.class);
	    	targetOptional.ifPresent(target ->target.appendJavaScript(lilScript));			
    		*/
    	   
    	    }
    		catch (Exception e)
    		   {
    			
    			e.printStackTrace();
    			
    		   }
    		}
    	       
    		public void onAfterRender()   
	    		{
    			try
    			{
	    	    super.onAfterRender();	   
	    	   
	    	    String lilScript;
	    	    if (didDelete)      
	    	    	{
	    	    	if (afterDeleteJobNumber.length() >= 7 )
	    	    		{
	    	    		lilScript =   "var elemm = document.getElementById('" + afterDeleteJobNumber + "');"  + " setTimeout(() => elemm.focus(), 0);    sessionStorage.clear();";
	    	    		Optional<AjaxRequestTarget> targetOptional = RequestCycle.get().find(AjaxRequestTarget.class);
	    	    		targetOptional.ifPresent(target ->target.appendJavaScript(lilScript));
	    	    		}
		    		             
	    	    	}    
	    	    else if (!didOnClose)      
				    {
	    	    	lilScript = "var elemm = " + "document.getElementById('" + gExpAssay + "');" +"document.getElementById('scrollContainer').style.overflow = \"auto\";"   + "setTimeout(() => elemm.focus(), 0);sessionStorage.clear(); ";
		    		Optional<AjaxRequestTarget> targetOptional = RequestCycle.get().find(AjaxRequestTarget.class);
		    		targetOptional.ifPresent(target ->target.appendJavaScript(lilScript));
			           
				    }    
	    	    else     
	    	    	{
	    	    	lilScript = "var elemm = " + "document.getElementById('" + gJobId+ "');"  + "document.getElementById('scrollContainer').style.overflow = \"auto\";"     + " setTimeout(() => elemm.focus(), 0);sessionStorage.clear();";
		    		Optional<AjaxRequestTarget> targetOptional = RequestCycle.get().find(AjaxRequestTarget.class);
		    		targetOptional.ifPresent(target ->target.appendJavaScript(lilScript));
	    	    	
	    	    	}
	    		      
	    	didOnClose = false;           
	    	didDelete = false;  
	 
    			}
    			catch (Exception e)
    			{
    				
    				e.printStackTrace();
    				
    			}
	    	}
    	
    	    
    	//issue 328
    	 @Override
    	 public void renderHead( IHeaderResponse response)
    	     {
    		 try 
    		 {
    		
    		 String bigScript ;
    		 String lScript;
    		 bigScript = " document.getElementById('scrollContainer').scrollTop= sessionStorage.getItem(\"scrollPosition\");    document.getElementById('secondaryScroll').scrollTop= sessionStorage.getItem(\"scrollPosition2\"); ";
    		 lScript = "var elemm = " + "document.getElementById('" + gExpAssay + "');"   + "elemm.focus(); ";
    		 response.render(OnDomReadyHeaderItem.forScript( bigScript)); 
    		
    		 }
    		 catch (Exception e)
    		 {
    	
    		 e.printStackTrace();
    		 
    		 }
    	     }      
		
    	 public ProgressTrackingAdminDetailPageForm (final String id)    
			{		
			super(id, new CompoundPropertyModel(procTracDetails ));	
			glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD == null ? null : piDD.userNameField.getDefaultModelObjectAsString(),   caDD == null ? null : caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,null,null);
			glPTDAllExp.addAll(glPTD);
		    commentStringMap = produceCommentMap ();  
		    batchHighlightMap = producebatchHighlightMap (glPTD) ;    
		   
		    
		   tbody = new WebMarkupContainer("tbody");    
	       add (tbody);    
		   tbody.setOutputMarkupId(true);
		   
			
			///////////////////////////////////////////////////////////////////////
			///////////////////////////////////////////////////////////////////////
			//////////////////////////////////////////////////////////////////////
			///// edit progress
			 String title = "Edit Progress";  
		
			// ProcessTrackingDetails ptdd = nList.get(0);
			 editProcessTrackingDetailDialog = new EditProcessTrackingDetailDialog ("editProgressDialog",  title, new Model <ProcessTrackingDetails> (glPTD.get(1)),  false, lptrackingDTO )			   
				{ // NOSONAR
				private static final long serialVersionUID = 1L;   	
			    @Override
				public void onClick(AjaxRequestTarget target, DialogButton button)
					{	
			    	int retCode = 0;
			    	// issue 205.
			    	if (button.toString().equals("Done"))          
		    			{
			    		String placeHolderHoldDate;
			    	    String placeHolderCompletedDate;
			    	    int placeHolderDetailOrder;
			    		placeHolderHoldDate = processTrackingDetailsDTO.getDateOnHold();
			    		placeHolderCompletedDate = processTrackingDetailsDTO.getDateCompleted();
			    		placeHolderDetailOrder = processTrackingDetailsDTO.getDetailOrder();
			    		String lJobid = processTrackingDetailsDTO.getJobID();
			    		gprocessTrackingDetailsDTO = (ProcessTrackingDetailsDTO) editProcessTrackingDetailDialogForm.getModelObject();
			    		processTrackingDetailsDTO = (ProcessTrackingDetailsDTO)  editProcessTrackingDetailDialogForm.getModelObject();
			    		processTrackingDetailsDTO.setDetailOrder(placeHolderDetailOrder);
			    		processTrackingDetailsDTO.setDateOnHold(placeHolderHoldDate);
			    		processTrackingDetailsDTO.setDateCompleted(placeHolderCompletedDate);	    		
			    		processTrackingDetailsDTO.setJobID(lJobid);
			    		gprocessTrackingDetailsDTO.setJobID(lJobid);       
			    		retCode = editProcessTrackingDetailDialog.editProcessTrackingDetailDialogForm.saveChanges(gprocessTrackingDetailsDTO, target);
			    		
		    			}
			    	if (button.getName().equals("submit2") )   
			    		{
			    		
			    		}	
			    if (retCode == 0)
			    	{
		            
			    	///////////////////////////////////
			    	//////   issue 350
			    	
			    
		            	try
		            	{
		            	
		            	MarkupCache.get().clear();
		            	didOnClose = true;     
		            	////commentStringMap = produceCommentMap ();  
		            	if (callingLink.equals("projectDetails"))        
		            	    return;
		            	    
		            	List <ProcessTrackingDetails> lPTD = new ArrayList <ProcessTrackingDetails> ();
		            	gptd = processTrackingService.loadById(gJobId);
		            	processTrackingService.initializeProcessKids(gptd);
		            	
		            	// issue 318 put in up to date assigned to 
		            	for (int dateAssignedIdx=0; dateAssignedIdx<glPTD.size(); dateAssignedIdx++)
		        			{
		        		    if (glPTD.get(dateAssignedIdx).getJobid().length() < 7 )
		        			   continue;
		        		 
			                if (glPTD.get(dateAssignedIdx).getJobid().equals(gptd.getJobid()))
			        		   {
			        		   glPTD.get(dateAssignedIdx).setAssignedTo(gptd.getAssignedTo());	        		    	
			        		   break;
			        		   }     
		        		    
		        			}         	
		            	//////////////////////////////////////////
		            	
		    
		            	// issue 298
		    			List <ProcessTrackingDetails> lstPtdIncludingBelow = processTrackingService.loadAllTasksBelowEditedExperiment(gptd.getExperiment().getExpID(), gptd.getAssay().getAssayId() , gptd.getDetailOrder(), assignedTo);
		            	List <String> jobIDList = new ArrayList <String> ();
		            	int j = 0;
		            	int countingIndex = 0;
		            //	for ( ProcessTrackingDetails sPTD : lstPtdIncludingBelow)
		            	for ( int i=0; i< lstPtdIncludingBelow.size(); i++)
		            		{ 
		            		ProcessTrackingDetails sPTD = lstPtdIncludingBelow.get(i);
		            		jobIDList.add(sPTD.getJobid());
		            		processTrackingService.initializeProcessKids(sPTD);
		            		}    
		            	/// issue 290
		            	List <String> statusList = new ArrayList <String> ();
		            	if (completed)
		            		statusList.add("Completed");
		             	if (inQueue)
		            		statusList.add("In queue");
		             	if (inProgress)
		            		statusList.add("In progress");
		             	if (onHold)
		            		statusList.add("On hold"); 
		             	/// issue 355
		             	if (upComing)
		            		statusList.add("Upcoming"); 
		             	   
		            	for (int i=0; i<glPTD.size(); i++)
		            		{
		            		    
		            		if (jobIDList.contains(glPTD.get(i).getJobid()))
		        				{            		
		            			lPTD.add(lstPtdIncludingBelow.get(j));  
		            			j++;    
		        				}
		            		else 
		            			lPTD.add(glPTD.get(i));    
		            		}
		            	
		            	glPTD =  new ArrayList <ProcessTrackingDetails> ();
		            	glPTD.addAll(lPTD);
		
		            	lPTD = new ArrayList <ProcessTrackingDetails> ();
		            	boolean isStatus = false;
		            	boolean isAssignedTo = false;
		            	
		            	for (int i=0; i<glPTD.size(); i++)
			        		{
		            		isStatus = false;
		            		isAssignedTo = false;
			    			if (statusList.contains(glPTD.get(i).getStatus()))
			    				isStatus = true;  
			    			// issue 298
			    			if (!StringUtils.isNullOrEmpty(assignedTo) && glPTD.get(i).getAssignedTo() != null &&  glPTD.get(i).getAssignedTo().getFullNameByLast().equals(assignedTo))	           
			    				isAssignedTo = true;
			    			if (StringUtils.isNullOrEmpty(assignedTo))
			    				isAssignedTo = true;
			    			if (isStatus && isAssignedTo)	    				
			    			    lPTD.add(glPTD.get(i)); 
			        		}
		            	   
		            	glPTD =  new ArrayList <ProcessTrackingDetails> ();
		            	glPTD.addAll(lPTD);
		            	lPTD = new ArrayList <ProcessTrackingDetails> ();
		            	j = 0;
		            	jobIDList = new ArrayList <String> ();
		            	// issue 298
		            	lstPtdIncludingBelow = processTrackingService.loadAllTasksBelowEditedExperiment(gptd.getExperiment().getExpID(), gptd.getAssay().getAssayId() , gptd.getDetailOrder(), null);
		            	//for ( ProcessTrackingDetails sPTD : lstPtdIncludingBelow)
		            	for (int i=0; i<lstPtdIncludingBelow.size(); i++)
			        		{ 
		            		ProcessTrackingDetails sPTD = lstPtdIncludingBelow.get(i);
		            		
			        		jobIDList.add(sPTD.getJobid());
			        		processTrackingService.initializeProcessKids(sPTD);
			        		}    
		            	    
		            	// issue 298
		            	j=0;
		            	
		            
		            	List <String> donejobid = new ArrayList <String> ();
		            	
		            	for (int i=0; i<glPTDAllExp.size(); i++)              
			        		{
		            		if (glPTDAllExp.get(i).getJobid().length()<  7 )
		            			continue;
		            		
		            		if (donejobid.contains(glPTDAllExp.get(i).getJobid()))   
		                        continue;
		            		donejobid.add((glPTDAllExp.get(i).getJobid())  ) ;   
		            		
		            		
			        		if (jobIDList.contains(glPTDAllExp.get(i).getJobid()))
			    				{  
			        			// added countingindex issue 350
			        		
			        			lPTD.add(countingIndex, lstPtdIncludingBelow.get(j));  
			        			j++;    
			    				}
			        		else    
			        			lPTD.add(countingIndex, glPTDAllExp.get(i));   
			        		if (glPTDAllExp.get(i).getJobid().length()>= 7 )
		            			countingIndex++;
		            		
			        		}
		            	glPTDAllExp =  new ArrayList <ProcessTrackingDetails> ();
		            	glPTDAllExp.addAll(lPTD);
		
		            	lPTD = new ArrayList <ProcessTrackingDetails> ();
		            	j = 0;
		            	for (int i = 0; i<glPTDAllExp.size(); i++ )       
			        		{
		            		isStatus = false;
		            		isAssignedTo = false;  
		            		if (statusList.contains(glPTDAllExp.get(i).getStatus()))   
			    				isStatus = true;       
			    			// issue 298
			    			if (!StringUtils.isNullOrEmpty(assignedTo) && glPTDAllExp.get(i).getAssignedTo() != null &&  glPTDAllExp.get(i).getAssignedTo().getFullNameByLast().equals(assignedTo))	           
			    				isAssignedTo = true;
			    			if (StringUtils.isNullOrEmpty(assignedTo))
			    				isAssignedTo = true;
			    		//	if (isStatus && isAssignedTo)
			    			if (isStatus)
			    			    lPTD.add(j++, glPTDAllExp.get(i));  
			        		} 
		            	         
		            	lPTD =processTrackingService.grabNonFinishedProjects(finishedExp, lPTD, false);
		            	glPTD = processTrackingService.grabNonFinishedProjects(finishedExp, glPTD, false);
		            
		            	
		            	glPTDAllExp =  new ArrayList <ProcessTrackingDetails> ();   
		            	lPTD = processTrackingService.addBlankLinksToPtdList (lPTD, false); 
		            	glPTDAllExp.addAll(lPTD);            
		            	// issue 298
		            	glPTD = processTrackingService.addBlankLinksToPtdList (glPTD, false); 
		         	  
		            	// issue 326
		            /// definitely	isExpandedMap.put(gptd.getExperiment().getExpID()+ gptd.getAssay().getAssayId(), "+"); // issue 326
		            	
		            	glPTDforComments = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, null, false, true, true, true, true, false);
		            	commentStringMap = produceCommentMapForExpAssay (gptd.getExperiment().getExpID(), gptd.getAssay().getAssayId());
		            	// issue 342
		            //	glPTD = processTrackingService.grabNonFinishedProjects(finishedExp, glPTD);
		            //	target.add(progressTrackingAdminDetailPage);
		            	target.add(progressTrackingAdminDetailPageForm);
		            	}
		            	catch (Exception e)
			            	{
			            	e.printStackTrace();    
			            	}
		            
			    	
			    	/// issue 350
		            	
		            	
		            	piDD.feedback.setVisible(false);
						caDD.feedbackContact.setVisible(false);
						//exTitle.add(new AttributeModifier("style", "display:none;"));
						//target.add(progressTrackingAdminDetailPage);    
						target.add(piDD.feedback);
						target.add(caDD.feedbackContact);	
		            	
		            	
		            ////////////////////////////	
		            	
			    	
			    	/////////////////////////////////////
			    	/////////////////////////////////////
			    	super.close(target, button); 
			    	batchHighlightMap = producebatchHighlightMap (glPTD) ;// issue 350
			    	target.add(progressTrackingAdminDetailPageForm);   
			    	/*MarkupCache.get().clear();
			    	getMarkupResourceStream(markupContainer, containerClassl) ;
			    	target.add(gantChart);  */    
			    	}
			    	
				}
			    @Override
				public void onConfigure(JQueryBehavior behavior)
				    {
					// class options //
					behavior.setOption("autoOpen", false);
					behavior.setOption("modal", true);
					//behavior.setOption("resizable", this.isResizable());
					behavior.setOption("resizable",false);
					behavior.setOption("movable", false);
					behavior.setOption("draggable", false);
					behavior.setOption("sticky", true);
					behavior.setOption("width", 1050);
					behavior.setOption("title", Options.asString(this.getTitle().getObject()));
					behavior.setOption("height",380);
					//behavior.setOption("height", 1000);
				    behavior.setOption("autofocus", true);  
				    } 
			    
			    @Override
				public Form<?> getForm() 
					{
					// TODO Auto-generated method stub
				    form.setMultiPart(true);
					return this.form;
					}
			    @Override
				public DialogButton getSubmitButton() 
			    	{
					// TODO Auto-generated method stub
					return this.submitButton;    
			    	}	 
			    @Override
				protected void onOpen(IPartialPageRequestHandler handler)
					{    
			    	// issue 303
			AjaxRequestTarget target = (AjaxRequestTarget) handler;      
			    	
			    	String msg = "Hey there";
			    	String msg2 = "Hello there";
			    	//gdateOnHoldString    
			      ////////  ** String changeStyle = "document.getElementById('dateHold').value= '2023-10-31';";
			    	String changeStyle = "document.getElementById('dateHold').value= '" + gdateOnHoldString + "';";
			    	String changeStyle2 = "document.getElementById('dateComplete').value= '" + gdateCompletedString + "';";
			    	
			    	
			        target.appendJavaScript( changeStyle );
			        target.appendJavaScript (changeStyle2 );
			        /// issue 303 
			        ////
			        String changeBackground = "  document.getElementById('dateHold').style.backgroundColor = 'transparent';  " +
		    	    		"  document.getElementById('dateHold').style.color = 'transparent';  "   + "document.getElementById('dateHold').value= '" +   "';" ;
			        
			        String changeBackgroundc = "  document.getElementById('dateComplete').style.backgroundColor = 'transparent';  " +
		    	    		"  document.getElementById('dateComplete').style.color = 'transparent';  "   + "document.getElementById('dateComplete').value= '" +   "';" ;
			        
			        
			        String listenerstr = "document.getElementById('dateHold').addEventListener('keyup', function(event) { " + 
		    	    	   	" if (event.keyCode == 13 || event.keyCode == 46) { " + 
			                  changeBackground + 
		    		 " } " + 
				     "});";    
		    	    
		    	    target.appendJavaScript(  listenerstr  );   
		    	    
		    	    // issue 303
		    	    String listenerstrc = "document.getElementById('dateComplete').addEventListener('keyup', function(event) { " + 
		    	    	   	" if (event.keyCode == 13 || event.keyCode == 46) { " + 
			                  changeBackgroundc + 
		    		 " } " + 
				     "});";
		    	    
		    	    target.appendJavaScript(  listenerstrc  );   
			        
			        
			        
			        ////	target.appendJavaScript("alert(' here is change value   ' + document.getElementById('dateHold').value "   + ");");
					   
			    // issue 303
		            if (StringUtils.isNullOrEmpty(gdateOnHoldString)) 
		        	    target.appendJavaScript( changeBackground  );
		        	    
		        	    
						////////progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.dateFldOnHoldDP.add(new AttributeModifier("style","color : #D3D3D3; background-color:#D3D3D3;")); 
					  ///////  target.add(editProcessTrackingDetailDialog);
		            if (StringUtils.isNullOrEmpty(gdateCompletedString)) 
			    	    target.appendJavaScript(  changeBackgroundc  );

						////////progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.dateFldOnHoldDP.add(new AttributeModifier("style","color : #D3D3D3; background-color:#D3D3D3;")); 
		 			
					}
			       
			    @Override
				public void onClose(IPartialPageRequestHandler handler, DialogButton button) 
				    {
					form.setMultiPart(true);
					AjaxRequestTarget target = (AjaxRequestTarget) handler;
				    }

				@Override
				protected void onSubmit(AjaxRequestTarget target, DialogButton button) 
						    {
					    	// TODO Auto-generated method stub	
					    //	target.add(feedback);
					    	target.add(this);
					    	target.add(this.form);
						    }
						@Override
						protected void onError(AjaxRequestTarget target, DialogButton button) 
						    {
									
						    }			
						@Override
						protected List<DialogButton> getButtons()
						    {
							List <DialogButton> dialogButtonList = new ArrayList <DialogButton> ();
							
							dialogButtonList.add( new DialogButton("submit3", "Done")) ;
							//dialogButtonList.get(0).setEnabled(worklist.getOpenForUpdates());
							return dialogButtonList;
						    }
			            }; 
			
			
			            add(editProcessTrackingDetailDialog) ;   
			
			
			
			//////////////////////////////////editprogress//////////////////////////////////////
			            ////////////////////////////////////////
			            //////////////////////////////
			exTitle= new WebMarkupContainer("exTitle")
			
			{
		  /*  @Override 
		    
		    	public boolean isVisible()
					{
					return !dropDownHappening;
					} */
			};
			
			exTitle.setOutputMarkupId(true);
			
			if (dropDownHappening)				
				exTitle.add(new AttributeModifier("style", "background-color:white;"));
			else
				exTitle.add(new AttributeModifier("style", "display:none;"));   
	    	add (exTitle)	;        
	            
			// issue 318
			assayShortHandMap = processTrackingService.populateAssayShortHandMap();
		   // super(id); 
			/////  set it back  setExpID("EX01266");
			numSampleMap = buildNumberOfSamplesMap ();
			investigatorAndContactMap = buildInvestigatorAndContactMap();
			serviceRequestMap = buildServiceRequestMap();
			//// sampleTypeMap = buildSampleTypeMap();
			// issue 292
			sampleTypeMap =  processTrackingService.createSampleTypeStringMapFromList();
			
			// issue 394
			genusMap =  processTrackingService.createGenusStringMapFromList();
			
			final ModalWindow modal2= new ModalWindow("modal2");
			modal2.setInitialWidth(1580);
	        modal2.setInitialHeight(600);
	        modal2.setWidthUnit("em");
	        modal2.setHeightUnit("em");  
	        // issue 290
	        /// issue 318
	        glPTDforComments = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, true, inQueue, false);
	        add (piDD = buildSearchByPIPanel("PIDropDown"));
	        piDD.userNameField.add(new AttributeModifier("size", "41"));
	      
	        add  (caDD = buildSearchByCAPanel("CADropDown")); 	
	        caDD.userNameField.add(new AttributeModifier("size", "41"));     
	        piDD.setOutputMarkupId(true);
	        caDD.setOutputMarkupId(true);
	        // issue 342
	        glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, completed, inQueue, false,piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,null, null);
	        glPTDAllExp.addAll(glPTD);
	        commentStringMap = produceCommentMap ();    
	        
	     // issue 262
	    	  confirmBehavior = new   
	    	        AbstractDefaultAjaxBehavior() 
	    		        { 
	    		        @Override 
	    				protected void respond(AjaxRequestTarget target)    
	    		            {  
	    		        	int indexx = 0;
	    				    try 
	    				        {    
	    				    	// issue 233 
	    				        processTrackingService.deleteTrackingDetails(gPtd.getJobid());
	    				        // issue 290
	    				        //
	    				        //
	    				        // issue 290
	    				        int sz = glPTD.size();
	    				        for (int i = 0; i< sz; i++)
	    				        	{
	    				        	
	    				        	if (gPtd.getJobid().equals(glPTD.get(i).getJobid()))
	    				        	    {
	    				        		glPTD.remove(i);
	    				        		indexx++;	        	
	    				        		break;
	    				        	    }
	    				        	indexx++;       
	    				        	}
	    				          
	    				        if (indexx == 1 && glPTD.size() >1)
	    				        	afterDeleteJobNumber = glPTD.get(indexx++).getJobid();
	    				        else
	    				            if (indexx >= glPTD.size())
	    				            	afterDeleteJobNumber = glPTD.get(glPTD.size() -1).getJobid();
	    				        else
	    				        	afterDeleteJobNumber = glPTD.get(indexx).getJobid();
	    				        	
	    				        if (afterDeleteJobNumber.length()<7)
	    				        	{
	    				        	sz = glPTD.size();
	    				        	for (int i=indexx; i<sz; i++)
	    				        		{
	    				        		if (glPTD.get(i).getJobid().length()>=7)
	    				        			{
	    				        			afterDeleteJobNumber = glPTD.get(i).getJobid();
	    				        			break;
	    				        			}
	    				        		}
	    				        	
	    				        	}
	    				        
	    				        sz = glPTDAllExp.size();
	    				        for (int i = 0; i< sz; i++)
	    				        	{
	    				        	if (gPtd.getJobid().equals(glPTDAllExp.get(i).getJobid()))
	    				        	    {
	    				        		glPTDAllExp.remove(i);
	    				        		break;
	    				        	    }
	    				        	
	    				        	}
	    				        glPTDforComments = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, true, true, true, true, false);
	    		            	commentStringMap = produceCommentMapForExpAssay (gPtd.getExperiment().getExpID(), gPtd.getAssay().getAssayId());
	    		             	didDelete = true; 
	    		             	
	    		             	// issue 342
	    		              	glPTD =processTrackingService.grabNonFinishedProjects(finishedExp, glPTD, true);
	    		            	glPTDAllExp = processTrackingService.grabNonFinishedProjects(finishedExp, glPTDAllExp, true);
	    		            
	    		            	batchHighlightMap = producebatchHighlightMap (glPTD) ;
	    				        target.add(progressTrackingAdminDetailPageForm);
	    				        
	    				        //// issue 350
	    				        
	    				        
	    				        /////
	    				        
	    				        } 
	    				    catch (Exception e) 
	    				        { 				        
	    				        } 
	    				     }     
	    				 }; 
	        
	        add (confirmBehavior);       
	    	add(new AjaxCheckBox("onHold", new PropertyModel<Boolean>(this, "onHold"))
				{
				public void onUpdate(AjaxRequestTarget target)
					{
					glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue,false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
					batchHighlightMap = producebatchHighlightMap (glPTD) ;
					/// issue 394
					
					clearAndPopulateGenusAndSt ();
					
					
					
					target.add(progressTrackingAdminDetailPage);   
					
					
					
					
					}
				});
	        
	        ////////////////////////////////////////////////////
	        
	    	///////////////////////////////////////////////////
	    	
	    	// issue 290
	     	add(inProgCheckBox = new AjaxCheckBox("inProgress", new PropertyModel<Boolean>(this, "inProgress"))
				{
				public void onUpdate(AjaxRequestTarget target)
					{
	  
					glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
					clearAndPopulateGenusAndSt ();
					batchHighlightMap = producebatchHighlightMap (glPTD) ;
					
					target.add(progressTrackingAdminDetailPage);
					}
				});
	     	
	     	
	     	
	     	     
	    	///////////////////////////////////////////////////
	     	
	     	// issue 342
	    	add(finishedExpCheckBox = new AjaxCheckBox("finishedExp", new PropertyModel<Boolean>(this, "finishedExp"))
			{
	    	@Override
			public boolean isEnabled()
			    {
				return completed;
				}	
			public void onUpdate(AjaxRequestTarget target)
				{ 
				glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
				clearAndPopulateGenusAndSt ();
				batchHighlightMap = producebatchHighlightMap (glPTD) ;
				
				target.add(progressTrackingAdminDetailPage);
				
				}
				});        
	     	
	    	add(inQueueCheckBox = new AjaxCheckBox("inQueue", new PropertyModel<Boolean>(this, "inQueue"))
			{
			public void onUpdate(AjaxRequestTarget target)
				{ 
				glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
				clearAndPopulateGenusAndSt ();
				batchHighlightMap = producebatchHighlightMap (glPTD) ;
				target.add(progressTrackingAdminDetailPage);   
				}
			});  
	    	
	    	
	    	//// issue 355
	    	add(upComingCheckBox = new AjaxCheckBox("upComing", new PropertyModel<Boolean>(this, "upComing"))
			{
			public void onUpdate(AjaxRequestTarget target)
				{ 
				 glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
				 clearAndPopulateGenusAndSt ();
				 batchHighlightMap = producebatchHighlightMap (glPTD) ;
				target.add(progressTrackingAdminDetailPage);  
				
				}
			});  
	    	
	    	
	    	
	    	
	     
	    	     
	    	// issue 333
	     	add(allPIsCheckBox = new AjaxCheckBox("allPIs", new PropertyModel<Boolean>(this, "allPIs"))
				{
				public void onUpdate(AjaxRequestTarget target)
					{ 
					if (allPIs)
						{
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
						piDD.userNameField.clearInput();
						piDD.userNameField.setModelObject(null);
						piDD.feedback.setVisible(false);
						caDD.feedbackContact.setVisible(false);
						exTitle.add(new AttributeModifier("style", "display:none;"));
						batchHighlightMap = producebatchHighlightMap (glPTD) ;
						clearAndPopulateGenusAndSt ();
						target.add(progressTrackingAdminDetailPage);  
						
						target.add(piDD.feedback);
						target.add(caDD.feedbackContact);
						}
					
					}
				}); 
	     	
	     	add(allContactsCheckBox = new AjaxCheckBox("allContacts", new PropertyModel<Boolean>(this, "allContacts"))
				{
				public void onUpdate(AjaxRequestTarget target)
					{ 
					if (allContacts)
						{
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
						caDD.userNameField.clearInput();
						caDD.userNameField.setModelObject(null);
						piDD.feedback.setVisible(false);
						caDD.feedbackContact.setVisible(false);
						exTitle.add(new AttributeModifier("style", "display:none;"));
						clearAndPopulateGenusAndSt ();
						batchHighlightMap = producebatchHighlightMap (glPTD) ;
						
						target.add(progressTrackingAdminDetailPage);
						target.add(piDD.feedback);
						target.add(caDD.feedbackContact);
						}
					
					}
				}); 
	     	
	     	
	     	
	     	
			add(completedCheckBox = new  AjaxCheckBox("completed", new PropertyModel<Boolean>(this, "completed"))
				{
				public void onUpdate(AjaxRequestTarget target)
					{  
					glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
					clearAndPopulateGenusAndSt ();
					batchHighlightMap = producebatchHighlightMap (glPTD) ;
					target.add(progressTrackingAdminDetailPage);  
					}
				});
	        add(new Label("titleLabel", "View/Edit Workflows"));    
	        // issue 350
	        batchHighlightMap = producebatchHighlightMap (glPTD) ;
	    	userNamesDD= new DropDownChoice("assignedTo", new PropertyModel<String>(this, "assignedTo"),   new ArrayList <String> ())
			    {
				
				}
				;			
			userNamesDD.setOutputMarkupId(true);
			add(userNamesDD);
			userNamesDD.setChoices(userService.allAdminNames(false));			
			userNamesDD.add(buildStandardFormComponentUpdateBehavior("change", "updateUser"));
			add(experimentDD = buildExperimentDropDown("experimentDropDown"));	
			final AutoCompleteTextField gsfield=newAjaxField("genusName", 60, "Genus");
			genusLabel = newHiddenLabel(this,"hiddengenus", gsfield);
			
			add(genusLabel);
			
			
			
			
			final AutoCompleteTextField stField =newAjaxField("sampleTypeDesc", 60, "Sample Type");
			sampleTypeLabel = newHiddenLabel(this,"hiddenSampleType", stField);
			add (sampleTypeLabel);
			add (stField);
			
			///////////////////////////////////
			
			
			stField.add(new AjaxFormComponentUpdatingBehavior("change") {
			    @Override
			    protected void onUpdate(AjaxRequestTarget target) {
			        // Here, the model of genusField has changed.
			        target.add(sampleTypeLabel);  // Refresh the label in the browser  
			        glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
			    
			        // issue 394
			        target.add(tbody);     			          
			       
			    }
			});
			
			
			//////////////////////////////////   
			
			
			
			
			
			
			gsfield.add(new AjaxFormComponentUpdatingBehavior("change") {
			    @Override
			    protected void onUpdate(AjaxRequestTarget target) {
			        // Here, the model of genusField has changed.
			        target.add(genusLabel);  // Refresh the label in the browser
			        glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing,genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
			        
			        
			        /// issue 394
			       target.add(tbody);
			      
			    }
			});
			
			add(gsfield);
			 add(assayDescDD = buildAssayDescDropDown("assayDescDropDown"));
			experimentDD.add(buildStandardFormComponentUpdateBehavior("change", "updateExperiment"));
			assayDescDD.add(buildStandardFormComponentUpdateBehavior("change", "updateAssayDesc"));
	        
	        
	        ////////////////////////////////////////////////////
	        
	       // issue 333
	        piDD.add(new AjaxEventBehavior("click") {	
 
		      @Override
		        protected void onEvent(AjaxRequestTarget target) 
		            {
				    Request request = RequestCycle.get().getRequest();
				    String jsKeycode = request.getRequestParameters()
                         .getParameterValue("keycode").toString();
				    dropDownHappening = true;
				    exTitle.add(new AttributeModifier("style", "background-color:white;display:block;"));
				    target.add(exTitle);
				    allPIs = false;
				    target.add(allPIsCheckBox);				 //   target.add(progressTrackingAdminDetailPage);
				    piDD.feedback.setVisible(true);
				    caDD.feedbackContact.setVisible(false);
				    target.add(piDD.feedback);
				    target.add(caDD.feedbackContact);
				    target.appendJavaScript("document.getElementById(\"allPI\").checked = false; ");
				    target.add(allPIsCheckBox);
		            }  
		        });  
	        ///////////////////////////////////////////
	        
	            
	        
	        piDD.add(new AjaxEventBehavior("keydown") {			
    
				 //////////////////
		      @Override
			        protected void onEvent(AjaxRequestTarget target) {
		    	    exTitle.add(new AttributeModifier("style", "background-color:white;display:block;")); 
		    	    target.add(exTitle); 
		    	    allPIs = false;
		    	    allContacts = true;
		    	    target.appendJavaScript("document.getElementById(\"allPI\").checked = false; ");
				    target.add(allPIsCheckBox); 
				    target.appendJavaScript("document.getElementById(\"allcon\").checked = true; ");
				    target.add(allContactsCheckBox); 
				    caDD.userNameField.clearInput();
					caDD.userNameField.setModelObject(null);
					target.add(caDD.userNameField);
		        }  }); 
	        
	             
	        piDD.setOutputMarkupId(true);
	        
	        //issue 333
	        ////////////////////////
	        
	        caDD.add(new AjaxEventBehavior("click") {	
	        	 
			      @Override
			        protected void onEvent(AjaxRequestTarget target) 
			            {
					    Request request = RequestCycle.get().getRequest();
					    String jsKeycode = request.getRequestParameters()
	                         .getParameterValue("keycode").toString();   
					    dropDownHappening = true;
					    exTitle.add(new AttributeModifier("style", "background-color:white;display:block;"));
					    target.add(exTitle);
					 //   target.add(progressTrackingAdminDetailPage);
					    
					    allContacts = false;
					    allContactsCheckBox.setDefaultModelObject(false);              
					    target.appendJavaScript("document.getElementById(\"allcon\").checked = false;");
					    target.add(allContactsCheckBox);
					    
			            }  
			        });      
		        ///////////////////////////////////////////
		        
		        
		        
		        caDD.add(new AjaxEventBehavior("keydown") {			
	    
					 //////////////////
			      @Override
				        protected void onEvent(AjaxRequestTarget target) {
			    	    exTitle.add(new AttributeModifier("style", "background-color:white;display:block;")); 
			    	    target.add(exTitle); 
			    	    allContacts = false;
			    	    target.appendJavaScript("document.getElementById(\"allcon\").checked = false;");
					    target.add(allContactsCheckBox); 
					    allPIs = true;
			    	    allContacts = false;
			    	    target.appendJavaScript("document.getElementById(\"allPI\").checked = true; ");
					    target.add(allPIsCheckBox); 
					    piDD.userNameField.clearInput();
						piDD.userNameField.setModelObject(null);
						target.add(piDD.userNameField);
					   
			        }  }); 
		        
	        //////////////////////
	 	
	       add(modal2);       
	        
	        
	    	add( new AjaxLink<Void>("close")
				{
				public void onClick(AjaxRequestTarget target)
					{ 
					modal2.close(target);       
					}
				});	
	        
			///// issue 94
			//// issue 120
	    	
	    	
	    	///////////////////////////////////////////////////////////////////////// leave off here 
	    	/////////////////////////////////////////////////////////////////////////
	
			        tbody.add(listViewProgressTracking = new ListView("trackingDetail", new PropertyModel(this, "trackingListForExpAssay"))
						{
			        	private AjaxLink buildLinkExp(final String linkID,  final ModalWindow modal1 ,Project prj, String expId) 
				    		{
				    		// issue 39
				    		AjaxLink expLink;
				    		expLink =  new AjaxLink <Void>(linkID)
				    			{	
				    			/* @Override 
								public boolean isVisible()
									{
									return !dropDownHappening;
									} */
				    			@Override
				    			public void onClick(AjaxRequestTarget target)
				    				{
				    				modal1.setInitialWidth(625);
				    			    modal1.setInitialHeight(600);
				    			    callingLink = "projectDetails";
				    			    modal1.setPageCreator(new ModalWindow.PageCreator()
				    		    		{
				    		            public Page createPage()
				    		             	{
				    		            	return (new ProjectDetail2(new Model(prj)));
				    		             	}
				    		    		});
				    				modal1.show(target); 
				    				
				    				}
				    			};
				    		if (linkID.equals("eLink"))
				    		    expLink.add(new Label("experimentID", expId));
				    		return expLink;
				    		}
			        	
			        
			        	// issue 290
			        	private AjaxLink buildLinkBlank(final String linkID, String expID, String assayId) 
				    		{
				    		// issue 39
				    		AjaxLink expLink;
				    		expLink =  new AjaxLink <Void>(linkID)
				    			{			    		
				    			@Override
				    			public void onClick(AjaxRequestTarget target)
				    				{				
				    				
				    				}
				    			};
				    		if (linkID.equals("eLink"))
				    		    expLink.add(new Label("experimentID", expID + " " + assayId));
				    		
				    		return expLink;
				    		}
			        	
			        	//// issue 318 	
						private  AjaxLink buildExpandCommentsButtonBlank(String id)    
							{
							AjaxLink lnkButton;
							lnkButton  = new AjaxLink<Void> (id)
							    {
							    @Override
							    public void onClick(AjaxRequestTarget target)
							    	{
							    	
							    	
							    	}
							   
							    };
							   // linktext
							  //  labelModel = Model.of("+");
							   // label = new Label("labelId", labelModel);
								//label.setOutputMarkupId(true);
							    lnkButton.add(new Label("linktext"," "));
							    return lnkButton;
						    }
	
						////////////////////////////////////////////////////////////////////
			        	
			        	
						public void populateItem(final ListItem listItem)    
							{
							Label assayIDLabel;						
						    listItem.setEscapeModelStrings(false) ;        
							final ProcessTrackingDetails procTracDetails = (ProcessTrackingDetails) listItem.getModelObject();							     
							AjaxLink exAssayLink;
							AjaxLink commentExpandLink;
							AjaxLink commentExpandLinkButton;
							// issue 318
							tdContactWM = new WebMarkupContainer("tdContact")
									{
								   
									};
							tdServiceWM = new WebMarkupContainer("tdService")
									{
								
									};
							tdSampleType = new WebMarkupContainer("tdSampleType")
									{
								
									};
							tdgenus = new WebMarkupContainer("tdgenus")
									{
								
									};		
							tdDescription = new WebMarkupContainer("tdDescription")
									{
								
									};
							tdAssignedTo = new WebMarkupContainer("tdAssignedTo")
									{
								
									};
							tdDateStarted = new WebMarkupContainer("tdDateStarted")
									{
								
									};
							tdDateCompleted = new WebMarkupContainer("tdDateCompleted")
									{
								
									};	
							tdCommentHeader = new WebMarkupContainer("tdCommentHeader")
									{
								
									};	
									
								
								 			
							listItem.add(tdContactWM)	;	
							listItem.add(tdServiceWM);
							listItem.add(tdSampleType);
							listItem.add(tdgenus);
							listItem.add(tdDescription);
							listItem.add(tdAssignedTo);
							listItem.add(tdDateStarted);
							listItem.add(tdDateCompleted);
							// issue 328
							listItem.add(tdCommentHeader);
						
							
							String htmlStr2 = "style = \"display:none;\"";
							Label clabel2;
							Label clabel3;
							Label clabel4;
							Label clabel5;
							Label clabel6;
							Label clabel7;
							Label clabel8;
							Label clabel9;
							Label clabel10;
							Label clabel11;
							Label clabel12;
							Label clabel20;
							Label clabel21;
							Label clabel30;
							
							// issue 318
							if (procTracDetails.getJobid().length() < 7)            
								{
								Label clabel ;
								tdContactWM.add(clabel2 = new Label("ContactPI",   htmlStr2));
								tdContactWM.setVisible(false);
								expAssayStr = procTracDetails.getExperiment().getExpID() + procTracDetails.getAssay().getAssayId() ;
								//String htmlStr = "<tr><td colspan=\"11\" style=\"background-color:red\"> Hey there how are you wow wowo no way noway noway noway  </td></tr>";
								String htmlStr = "<td height=\"5px\" colspan=\"8\" style=\"background-color:#ADD8E6\"> " +  commentStringMap.get(expAssayStr) +  "</td>";
								clabel2.setEscapeModelStrings(false);
								clabel2.setVisible(false);
								tdSampleType.add(clabel3 = new Label("sampleType",   htmlStr2));
								tdSampleType.setVisible(false);							     
								clabel3.setVisible(false);
								
								// issue 394
								tdgenus.add(clabel30 = new Label("genus",   htmlStr2));
								tdgenus.setVisible(false);							     
								clabel30.setVisible(false);
								
								listItem.add(exAssayLink = buildLinkBlank("eLink",procTracDetails.getExperiment().getExpID() , procTracDetails.getAssay().getAssayId()  ));							
								exAssayLink.setVisible(true);
								listItem.add (commentExpandLinkButton = buildExpandCommentsButton("expandComments", procTracDetails.getExperiment().getExpID(), procTracDetails.getAssay().getAssayId()));
								listItem.add(assayIDLabel = new Label("assayID", htmlStr));
								assayIDLabel.setEscapeModelStrings(false);
								//assayIDLabel.add(new AttributeModifier("id", procTracDetails.getExperiment().getExpID()+ procTracDetails.getAssay().getAssayId()));
								tdCommentHeader.add(assayIDLabel);
								// issue 328
								tdCommentHeader.add(new AttributeModifier("id", procTracDetails.getExperiment().getExpID()+ procTracDetails.getAssay().getAssayId()));
						
								// issue 285   
								// issue 290
								// issue 328
								assayLabelMap.put(procTracDetails.getExperiment().getExpID()+ procTracDetails.getAssay().getAssayId(), assayIDLabel);
								tdDescription.add(clabel20 = new Label("taskdescription",   htmlStr2));
								clabel20.setVisible(false);
								tdDescription.setVisible(false);							
								tdServiceWM.add(clabel4 = new Label("serviceRequest",   htmlStr2));
								tdServiceWM.setVisible(false);					
								tdAssignedTo.add(clabel6 = new Label("assignedto",   htmlStr2));
								tdAssignedTo.setVisible(false);
								tdDateStarted.add(clabel5 = new Label("dateStarted",   htmlStr2));
								tdDateStarted.setVisible(false);
								clabel5.setVisible(false);							
								tdDateCompleted.add(clabel7 = new Label("datecompleted",   htmlStr2));	
								clabel7.setVisible(false);
								///define listItem.add(clabel8 = new Label("comments", new Model("--- "   )));				
								
								//tddcomments.setVisible(false);
								// issue 285			
								listItem.add(clabel9 = new Label("status", new Model("--- ")));		
								clabel9.setVisible(false);
								listItem.add(editAjaxLink = buildLinkToEditTrackingBlank("editTrackingAdmin"));	
								editAjaxLink.setVisible(false);
								listItem.add(deleteAjaxLink = buildLinkToDeleteTrackingBlank("deleteTrackingAdmin"));	
								deleteAjaxLink.add(deleteLabel = new Label("deleteLabel", new Model(" ")));
								deleteAjaxLink.setVisible(false);
								editAjaxLink.add(editLabel = new Label("editLabel", new Model(" ")));
								editLabel.setEscapeModelStrings(false);   
								return;
								}  //////////////////////////////////////////////////////
							// issue 290    
							//listItem.add(new Label("ContactPI",    new Model (investigatorAndContactMap.get(procTracDetails.getExperiment().getExpID())) ).setEscapeModelStrings(false));
							listItem.add (commentExpandLinkButton = buildExpandCommentsButtonBlank("expandComments"));
							clabel2 = new Label("ContactPI",    new Model (investigatorAndContactMap.get(procTracDetails.getExperiment().getExpID())) );
							clabel2.setEscapeModelStrings(false);
							tdContactWM.add( new Label("ContactPI",    new Model (investigatorAndContactMap.get(procTracDetails.getExperiment().getExpID())) ).setEscapeModelStrings(false));
							tdContactWM.setEscapeModelStrings(false);
							tdSampleType.add(  clabel3= new Label("sampleType", new Model (sampleTypeMap.get(procTracDetails.getExperiment().getExpID())      
							   		                   + "&nbsp;&nbsp;&nbsp;("  +  numSampleMap.get(procTracDetails.getExperiment().getExpID()) + ")"))     )  ;
							
							tdSampleType.setEscapeModelStrings(false);
							clabel3.setEscapeModelStrings(false);
							
							/// issue 394
							
							tdgenus.add(  clabel30= new Label("genus", new Model (genusMap.get(procTracDetails.getExperiment().getExpID()) )));     
			   		          
			
							tdgenus.setEscapeModelStrings(false);
			
							clabel30.setEscapeModelStrings(false);
							
							
							
							final Project withDocs = projectService.loadById(procTracDetails.getExperiment().getProject().getProjectID());
							tdServiceWM.add(clabel4 = new Label("serviceRequest", new Model(serviceRequestMap.get(procTracDetails.getExperiment().getExpID()))));
							    
						     listItem.add(exAssayLink = buildLinkExp("eLink", modal2, withDocs, procTracDetails.getExperiment().getExpID() ));
							// issue 290
							//// 318 listItem.add(assayIDLabel = new Label("assayID", new Model(procTracDetails.getAssay().getAssayId())));
						    listItem.add(assayIDLabel = new Label("assayID", new Model(assayShortHandMap.get(procTracDetails.getAssay().getAssayId()))));
						    //procTracDetails.getAssay().getAssayId()         
						    tdCommentHeader.add(assayIDLabel); 
							// issue 285      
							// issue 290
							assayIDLabel.add(AttributeModifier.replace("title",     procTracDetails.getAssay().getAssayName()    ));						
							//listItem.add(new Label("taskdescription", new Model(procTracDetails.getProcessTracking().getTaskDesc())));
							tdDescription.add(clabel20 =new Label("taskdescription", new Model(!edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(procTracDetails.getAlternateName()) ?  procTracDetails.getAlternateName()     :              procTracDetails.getProcessTracking().getTaskDesc())));				
			                
							////
							/// issue 350
							///         
							
							         
							
							// issue 350     
					
							if  ( (!edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(procTracDetails.getAlternateName())) && batchHighlightMap.get(procTracDetails.getExperiment().getExpID() +procTracDetails.getAssay().getAssayId() +  procTracDetails.getAlternateName().substring(procTracDetails.getAlternateName().lastIndexOf("-B")) ) != null									
									
									&& batchHighlightMap.get(procTracDetails.getExperiment().getExpID() +procTracDetails.getAssay().getAssayId() +  procTracDetails.getAlternateName().substring(procTracDetails.getAlternateName().lastIndexOf("-B")) ).equals(procTracDetails.getProcessTracking().getTaskDesc())
									)
							        {    
								    clabel20.add(new AttributeModifier("style", "color:blue;"));	    
								    tdDescription.add(new AttributeModifier("style", "background-color:white;"));
							        }
							   
							tdDateStarted.add(new Label("dateStarted", new Model( procTracDetails.convertToDateString( procTracDetails.getDateStarted() ))));
			                tdDateCompleted.add(clabel7 = new Label("datecompleted", new Model( procTracDetails.convertToDateString( procTracDetails.getDateCompleted() ))));	
							/////listItem.add(new Label("assignedto", new Model( procTracDetails.getAssignedTo().getFullName())));
							
							tdAssignedTo.add(clabel6 = new Label("assignedto",   new Model( procTracDetails.getAssignedTo().getFullName())));
						// define	listItem.add(cLabel = new Label("comments", new Model(edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(procTracDetails.getComments()) ? "" : (  procTracDetails.getComments().length() > 20 ?  procTracDetails.getComments().substring(0,20) :  procTracDetails.getComments()          )    )));				
							/// issue 318 
						//	definte tdCommentHeader.add(new AttributeModifier("id", procTracDetails.getJobid()));
							
			
						//	cLabel.setEscapeModelStrings(false);    
							// issue 285			
						//	cLabel.add(AttributeModifier.replace("title",     edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(procTracDetails.getComments()) ? "" :   procTracDetails.getComments()       )); 
							listItem.add(new Label("status", new Model(procTracDetails.getStatus())));		
							listItem.add(editAjaxLink = buildLinkToEditTracking("editTrackingAdmin",procTracDetails,modal2));	
							listItem.add(deleteAjaxLink = buildLinkToDeleteTracking("deleteTrackingAdmin",procTracDetails,modal2));	
							editAjaxLink.add(editLabel = new Label("editLabel", new Model("edit")));
							deleteAjaxLink.add(deleteLabel = new Label("deleteLabel", new Model("delete")));
							deleteLabel.setEscapeModelStrings(false);
							expAssayStr = procTracDetails.getExperiment().getExpID() + procTracDetails.getAssay().getAssayId() ;
							indexForDetail++;
							}                
						});	                 
			       
			        
	    	        }   ////////////// /////// end of constructor ProgressTrackingAdminDetailPage    
	         
	           /// end of wf
    	////////////////////////////////////////////////////////////
	
	
	
	private  AjaxLink buildExpandCommentsButton(String id, String expID, String assayId)    
	{
	
	lnkButton  =  new AjaxLink<Void> (id)
	    {
	    @Override
	    public void onClick(AjaxRequestTarget target)
	    	{   
	    	   
	    	String lcommentsForExpAssay = "";
	    	gExpAssay = expID + assayId;
	    	// issue 123
	    	Iterator it = isExpandedMap.entrySet().iterator(); 
	    	while (it.hasNext())    
				{ 
			    Map.Entry pairs = (Map.Entry)it.next(); 
			    if ( pairs.getKey().equals(expID + assayId))
			        {
			    	String expandIndicator = isExpandedMap.get(expID + assayId).equals("+") ? "-" : "+";
			    	isExpandedMap.put(expID + assayId, expandIndicator);
                    break;
			        }   
				}   
	    	        
	    	if (isExpandedMap.get(expID + assayId).equals("+"))	
	    		  commentStringMap.put (expID+ assayId , commentStringMap.get(expID + assayId).length() <= 35 ? commentStringMap.get(expID + assayId) : commentStringMap.get(expID + assayId).substring(0, 35));
	    	     
	    	if (isExpandedMap.get(expID + assayId).equals("-"))
	    		commentStringMap = produceCommentMapForExpAssay (expID ,  assayId) ;
		   // issue 328
		  //  String sscroll   =  " var elem = document.getElementById(\"scrollContainer\"); var elem2 = document.getElementById(\"secondaryScroll\");var scrollPosition = elem.scrollTop; var scrollPosition2=elem2.scrollTop; sessionStorage.setItem(\"scrollPosition\", scrollPosition); sessionStorage.setItem(\"scrollPosition2\", scrollPosition2); ";
	    	String sscroll   =  " var elem = document.getElementById(\"scrollContainer\"); var elem2 = document.getElementById(\"secondaryScroll\");var scrollPosition = elem.scrollTop; var scrollPosition2=elem2.scrollTop; sessionStorage.setItem(\"scrollPosition\", scrollPosition); sessionStorage.setItem(\"scrollPosition2\", scrollPosition2);";
	    	target.prependJavaScript(sscroll); 
	    	   
	    	String  lilScript = "var elemm = " + "document.getElementById('" + gExpAssay + "');" + " sessionStorage.setItem(\"elemheightbefore\", elemm.offsetHeight);    "  ;
	    	target.prependJavaScript(lilScript); 
	    	target.add(progressTrackingAdminDetailPageForm);
		       
		        
	    	}      
	       
	    };       
	 
	    lnkButton.add(new Label("linktext",(isExpandedMap.get(expID + assayId ))    ));
	    return lnkButton;
    } 
		   
	// issue 94	
	 
	private AjaxLink buildLinkToEditTracking(final String id, final ProcessTrackingDetails ptd, final ModalWindow modal1 ) 
		{
		// issue 39
		 AjaxLink lnk =  new AjaxLink<Void> (id)
			{
			@Override   
			public void onClick(AjaxRequestTarget target)
				{   
				didOnClose = true;
				gptd = ptd;   
				gJobId = ptd.getJobid();
				gExpAssay = ptd.getExperiment().getExpID() + ptd.getAssay().getAssayId();
				setModalDimensions(id, modal1); 
				// issue 328
				String scrollString   =  " var elem = document.getElementById(\"scrollContainer\"); var elem2 = document.getElementById(\"secondaryScroll\");var scrollPosition = elem.scrollTop; var scrollPosition2=elem2.scrollTop; sessionStorage.setItem(\"scrollPosition\", scrollPosition); sessionStorage.setItem(\"scrollPosition2\", scrollPosition2);";       
				target.appendJavaScript( scrollString );	
				/* modal1.setPageCreator(new ModalWindow.PageCreator()
					{
					public Page createPage() {   return setPage(id, modal1, ptd);   }
					});	
				    	modal1.show(target); */
				
				    	callingLink = "editTrackingDetails";
				    	
				  /////////////////////////////////////////////////////////////////////
				    	
				    	
				    	processTrackingService.initializeProcessKids(ptd);
						
						// issue 292
				    	progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.maxCompltDate = (processTrackingService.grabMaxCompletedDate 
						         (ptd.getExperiment().getExpID(), ptd.getAssay().getAssayId(),  ptd.getDetailOrder()));  
						progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.maxOnHoldDate = (processTrackingService.grabMaxOnHoldDate 
								(ptd.getExperiment().getExpID(),  ptd.getAssay().getAssayId(), ptd.getDetailOrder()));  
                         
						
						progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.setProcessTrackingDetailsDTO(ProcessTrackingDetailsDTO.instance(ptd));     
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.taskDescDD.setDefaultModelObject(  StringUtils.isNullOrEmpty(ptd.getAlternateName())    ?    ptd.getProcessTracking().getTaskDesc() : ptd.getAlternateName() );
				       // progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.dateFld.setDefaultModelObject(progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.getDateCompleted());
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.dateFldStarted.setDefaultModelObject(progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.getDateStarted());
				        
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.userNamesDD.setDefaultModelObject(ptd.getAssignedTo().getFullNameByLast());
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.statusDD.setDefaultModelObject(ptd.getStatus());
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.daysExpectedDD.setDefaultModelObject(ptd.getDaysExpected());
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.editProcessTrackingDetailDialogForm.textAreaNotes.setDefaultModelObject(ptd.getComments());
				             
				        
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.setProcessTrackingDetailsDTO(ProcessTrackingDetailsDTO.instance(ptd));   
				          
				        target.add(progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog);
				        // issue 344
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.setAlternateName(ptd.getAlternateName());
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.setTaskDesc(ptd.getProcessTracking().getTaskDesc());
				        
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.setAssignedTo(ptd.getAssignedTo().getFullNameByLast()); 
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.setStatus(ptd.getStatus()); 
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.setDaysExpected(ptd.getDaysExpected()); 
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.setDateOnHold(ptd.convertToDateString(ptd.getDateOnHold()));							        
				        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.setDetailOrder ( (ptd.getDetailOrder()));
				        if (ptd.getDateOnHold() != null)
						     gdateOnHoldString =   progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.editProcessTrackingDetailDialogForm.parseDateToyyyymmdd(progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.getDateOnHold());
						else 
							gdateOnHoldString = "";
						
						if (ptd.getDateCompleted() != null)
						     gdateCompletedString =   progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.editProcessTrackingDetailDialogForm.parseDateToyyyymmdd(progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.processTrackingDetailsDTO.getDateCompleted());
						else 
							gdateCompletedString = "";   
				       
						progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.taskDescDD.setDefaultModelObject(ptd.getProcessTracking().getTaskDesc());
						progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.lbatchLabel.setDefaultModelObject(StringUtils.isNullOrEmpty(ptd.getAlternateName())? "" : ptd.getAlternateName().substring( ptd.getAlternateName().indexOf("-B")    )   );
						
						listItemPicked = assignedToMap.get(ptd.getAssignedTo().getId());    
						
						
                        	
                        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.userNamesDD.setDefaultModel(Model.of(listItemPicked));  
                        progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.userNamesDD.setDefaultModelObject(listItemPicked); 
						//// JAK put initializing of assigned to here:
                     //   progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.userNamesDD.setDefaultModel(Model.of("Soni, Tanu"));  
                     //   progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.userNamesDD.setDefaultModelObject("Soni, Tanu"); 
					// issue 387
                         List <String> mycustomChoices = userService.allAdminNamesCreate(false);
                         mycustomChoices.remove("All Users");
                         if (!mycustomChoices.contains(listItemPicked))
                        		 {
                        	     mycustomChoices.add(listItemPicked);
                        		 }
                         
                         
                         progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.userNamesDD.setChoices(mycustomChoices );
                        
						
						 progressTrackingAdminDetailPageForm.editProcessTrackingDetailDialog.open(target);	
				    	
				    	    
				  /////////////////////////////////////////////////////////////////////  	
				    	
				    	
				    	
				}
			};
		gptd = ptd;
		//gJobId = ptd.getJobid();	
		
		return lnk;
		} 
	
	
	
	
	/// issue 290
	private AjaxLink buildLinkToEditTrackingBlank (final String id ) 
	{
	// issue 39
	 AjaxLink lnk =  new AjaxLink<Void> (id)
		{
		@Override
		public void onClick(AjaxRequestTarget target)
			{
			
			}
		};
	return lnk;
	}

	private AjaxLink buildLinkToDeleteTracking(final String id, final ProcessTrackingDetails ptd, final ModalWindow modal1 ) 
		{
		// issue 39
		 AjaxLink lnkbtn =  new AjaxLink<Void> (id)
			{		
			@Override
			public void onClick(AjaxRequestTarget target)
				{
				gPtd = ptd;
				gJobId = ptd.getJobid();
				//////gPtd = processTrackingService.loadById(ptd.getJobid());
				// mar2
				target.prependJavaScript("if (confirm(' Are you sure you want to remove task:"  + ( StringUtils.isNullOrEmpty(gPtd.getAlternateName()) ?      gPtd.getProcessTracking().getTaskDesc() :  gPtd.getAlternateName()    ) +  
                     " ')) { " +  confirmBehavior.getCallbackScript() + " }"  );					
				}
			};
		    
		return lnkbtn;    
		} 
	
	// issue 290
	private AjaxLink buildLinkToDeleteTrackingBlank(final String id ) 
	{
	// issue 39
	 AjaxLink lnk =  new AjaxLink<Void> (id)
		{		
		@Override
		public void onClick(AjaxRequestTarget target)
			{
							
			}
		};   
	return lnk;
	} 
	
	 private Page setPage(String linkID, final ModalWindow modal1, ProcessTrackingDetails ptd)
		{
		switch(linkID)
			{
			//case "detailMixture" : return new MixtureAliquotDetail (linkID, mix);
			case "editTrackingAdmin"   : editProcessTrackingDetail = new EditProcessTrackingDetail (getPage(), new Model <ProcessTrackingDetails> (ptd), modal1, false);
			                         return editProcessTrackingDetail;
			                        
			case "addTrackingAdmin"  : editProcessTrackingDetail =  new EditProcessTrackingDetail (getPage(), modal1);  
				                      return editProcessTrackingDetail;
				                    
			case "addTrackingAdminDefault" : progressTrackingDefaultPage = new ProgressTrackingDefaultPage	(linkID) ;
			                           return progressTrackingDefaultPage;
			                         
			//default :              return new MixtureAliquotDetail (linkID, mix);
			
			
			
			}
		return editProcessTrackingDetail;
		} 
	
	
	private void setModalDimensions(String linkID, ModalWindow modal1)
		{ 
		modal1.setInitialWidth(1500);
		modal1.setInitialHeight(790);
		}
	
	public List<String> getWfDetail()
		{
		// issue 287
		List <String> nWfList = processTrackingService.loadAllWFsAssigned(getExpID(), StringParser.parseId(assayDescID));
		return nWfList;
		}
	
	private AjaxFormComponentUpdatingBehavior buildStandardFormComponentUpdateBehavior(String event, final String response)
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
		    	    case "updateUser" : 
		    	    	// issue 292
		    	    	/*completed = false;     
	    	    		onHold = true;
	    	    		inProgress = true;
	    	    		inQueue = true;*/
		    	    	if (assignedTo.equals("All Users"))
		    	    		assignedTo = "";
		    	    	// issue 290     
		    	    	////don't always have completed flag    completed = false;
		    	    	// issue 333
		    	    	glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString()) ;
		    	    	clearAndPopulateGenusAndSt ();
		    	    	target.add(userNamesDD); 
		    	    	// issue 350
		    	    	batchHighlightMap = producebatchHighlightMap (glPTD) ;		        	    	
		    	    	target.add(completedCheckBox);
		    	    	target.add(progressTrackingAdminDetailPage);
		    	    	break;  
		    	        
		    	    case "updateStatus" : 
		    	    	target.add(progressTrackingAdminDetailPage);
		    	    	break;   
		    	    case "updateInProgress" :
		    	    	glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, true, true, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
		    	    	clearAndPopulateGenusAndSt ();
		    	    	batchHighlightMap = producebatchHighlightMap (glPTD) ;// issue 350
		    	    	target.add(progressTrackingAdminDetailPage);
		    	    	// issue 273
		    	    case "updateExperiment" :            
		    	    	assayDescID = null; // issue 290   
		    	    	// issue 333
		    	    	// issue 333
				    	glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false,piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
				    	clearAndPopulateGenusAndSt ();
				    	// issue 273
				    	// issue 292
				    	// issue 333
				    	
				    	// issue 333
				    	if (expID == null || expID.contentEquals("All Experiments")) 
				    		expID = null; 
				    		
				    	/********************
				    	completed = false;
	    	    		onHold = true;
	    	    		inProgress = true;
	    	    		inQueue = true;
		    	    	  if (expID == null || expID.contentEquals("All Experiments"))   
		    	    		{	
		    	    		 // issue 292
		    	    		
		    	    		expID = null; 
		    	    		assignedTo = null; // issue 290     
		    	    		glPTD = new ArrayList <ProcessTrackingDetails> ();
		    	    		glPTD.addAll(glPTDAllExp);   
		    	    		target.add(experimentDD);
		    	    		}*************/
		    	    	 // issue 287   
		    	    	newAliquotList.add("Choose One"); 
		    	    	newAliquotList.add("All Assays");
		    	    	// issue 287
		    	    	newAliquotList.addAll(processTrackingService.allAssayNamesForExpIdInTracking(expID, false));
		    	    	//assayDescDD.setChoices (processTrackingService.allAssayNamesForExpIdInTracking(expID, false));
		    	    	assayDescDD.setChoices (newAliquotList);
		    	    	assayDescID = " " ;
		    	    	
		    	    	batchHighlightMap = producebatchHighlightMap (glPTD) ;// issue 350
		    	    	// issue 401
		    	    	target.add(progressTrackingAdminDetailPage);
		    	    /////	assayDescDD.setDefaultModel(new Model ("All Assays"));   
		    	    	assayDescDD.setDefaultModelObject("All Assays");
		    	          
		    	    	target.add(assayDescDD);
		    	    	  
		    	    	
		    	    	//target.add(progressTrackingAdminDetailPage);
		    	    	break;
		    	    case "updateAssayDesc" :
		    	    	// issue 333
		    	    	// issue 292
		    	    	/*completed = false;
	    	    		onHold = true;
	    	    		inProgress = true;
	    	    		inQueue = true;*/
		    	    	if (!StringUtils.isNullOrEmpty (expID))
		    	    		newAliquotList.add("All Assays");
		    	    	newAliquotList.addAll(processTrackingService.allAssayNamesForExpIdInTracking(expID, false)  );		    	      	    	
						assayDescDD.setChoices (newAliquotList);	
						 if (assayDescID.equals("All Assays"))
		    	    		{	
		    	    		assayDescID = null;
		    	    		target.add(assayDescDD);
		    	    		}    
						// issue 333 
						 
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
						clearAndPopulateGenusAndSt ();
						batchHighlightMap = producebatchHighlightMap (glPTD) ;// issue 350
						target.add(progressTrackingAdminDetailPage);
						
						break;	 
		    	    case "updatePiSearch" :      
		    	    	break;
		    	    }
		    	}
		    };
		}
	
	
	// 290

	// issue 273
	 public DropDownChoice buildExperimentDropDown(final String id)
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
	
	    public String getExpID ()
			{
	    	return this.expID;
			}
	    
	    public void setExpID (String expID)
			{
	    	this.expID = expID;
			}
	    
		 public DropDownChoice buildAssayDescDropDown(final String id)
			{	
			 List <String> assayList = new ArrayList <String> ();
				assayList.add("All Assays");
				assayList.addAll(processTrackingService.allAssayNamesForExpIdInTracking(expID, false));
			assayDescDD =  new DropDownChoice<String>(id, new PropertyModel(this, "assayDescID" ), new ArrayList <String> ())
					{	
				    
				
				
			    /*  public void onComponentTagBody(final MarkupStream markupStream, final ComponentTag openTag)
					{
					List<?> choices = getChoices();
					final AppendingStringBuffer buffer = new AppendingStringBuffer((choices.size() * 50) + 16);
					final String selectedValue = getValue();
					buffer.append(getDefaultChoice(selectedValue));
					for (int index = 0; index < choices.size(); index++)
						{
						
							buffer.append("<option title=" + "\"" + choices.get(index).toString().trim() + "\"" +  " value=\"" + index + "\"" + "selected>" + choices.get(index).toString() + "</option>");
					
						}
					buffer.append('\n');
					replaceComponentTagBody(markupStream, openTag, buffer);
					}*/
				
				
				
				
				
					};		
					assayDescDD.setChoices (processTrackingService.allAssayNamesForExpIdInTracking(expID, false))	;						
			return assayDescDD;			
			}	 
		public String getAssignedTo() { return assignedTo; }
		public void setAssignedTo (String e) { assignedTo = e; }
		public String getStatus() { return status; }
		public void setStatus (String e) { status = e; }		
		public boolean getOnHold() { return onHold; }
		public void setOnHold (boolean e) { onHold = e; }
		public boolean getInProgress() { return inProgress; }
		public void setInProgress (boolean e) { inProgress = e; }
		public boolean getInQueue() { return inQueue; }
		public void setInQueue (boolean e) { inQueue = e; }
		public boolean getUpComing() { return upComing; }
		public void setUpComing (boolean e) { upComing = e; }
		
		
		//issue 342
		public boolean getFinishedExp() { return finishedExp; }
		public void setFinishedExp (boolean e) { finishedExp = e; }
		
		
		// issue 333
		public boolean getAllPIs () { return allPIs ; }
		public void setAllPIs  (boolean e) { allPIs  = e; }    
		
		// issue 333
		public boolean getAllContacts () { return allContacts ; }
		public void setAllContacts  (boolean e) { allContacts  = e; }
		
		
		public boolean getCompleted() { return completed; }
		public void setCompleted (boolean e) { completed = e; }
		public String getAssayDescID ()
			{
			return this.assayDescID;
			}    
		public void setAssayDescID (String assayDescID)
			{
			this.assayDescID = assayDescID;        
			}
    
		 public Map <String, String> buildNumberOfSamplesMap ()
			 {
			 Map <String, String> numberSamplesMap =  new HashMap<String, String>();
			 List <Object []> expAssayObjs = processTrackingService.listExpAssay();
			 Object [] currentTaskObj;			
			 for (Object [] lobj : expAssayObjs)   
			 	 {	
			     numberSamplesMap.put((String) lobj[0],  processTrackingService.grabNumberOfSamplesForEmail ((String) lobj[0]));
			 	 }   
			 return numberSamplesMap;
			 }
		 
		 public Map <String, String> buildSampleTypeMap ()
		 	{
			 sampleTypeMap = processTrackingService.grabAllSampleTypes();
			 return sampleTypeMap;
		 	}	
		 public Map <String, String> buildInvestigatorAndContactMap ()
			 {
			 Map <String, String> investigatorContactMap =  new HashMap<String, String>();
			 for (ProcessTrackingDetails ptd : processTrackingService.listProcTrackDetails())   
			 	 {	
				 // issue 394
				 investigatorContactMap.put(ptd.getExperiment().getExpID(),ptd.getExperiment().getProject().getClient().getLab() + ";"   + ptd.getExperiment().getProject().getContactPerson().getFullNameByLast() );
			 	 }   
			 return investigatorContactMap;   
			 }
		      
		 // issue 333    
		 /////////////////////////////////////////////////////////
		 
		 
		 GrabPILabelPanelTracking buildSearchByPIPanel(String id)
			{
			return new GrabPILabelPanelTracking(id)
				{
			
				@Override
				protected void onSelect(String contact, AjaxRequestTarget target)
					{
					try   
						{           
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false  , null, null, finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
						glPTD = processTrackingService.addBlankLinksToPtdList (glPTD, false); 
				        dropDownHappening = false;
				        exTitle.add(new AttributeModifier("style", "display:none;"));
					    target.add(exTitle);         
					    List <ProcessTrackingDetails> glPTDPI = new ArrayList <ProcessTrackingDetails> ();
					    for (int i=0; i<glPTD.size(); i++)
					    	{
					    	if (glPTD.get(i).getJobid().length() < 7)
					    		continue;
					    	
					    	if (glPTD.get(i).getExperiment().getProject().getClient().getLab().contains(contact))
					    		{
					    		glPTDPI.add(glPTD.get(i));
					    		}
					    	}
   
						 glPTD =  new ArrayList <ProcessTrackingDetails> ();
						 glPTD.addAll(glPTDPI);
						 glPTD = processTrackingService.addBlankLinksToPtdList (glPTD, false); 
					 
							/////////////////////
						 allPIs = false;
						 target.add(allContactsCheckBox);
						 target.add(allPIsCheckBox);
						 ///////////////////
						 glPTDBeforest = new ArrayList <ProcessTrackingDetails>();
						 glPTDBeforegenus = new ArrayList <ProcessTrackingDetails>();
						 glPTDBeforest.addAll(glPTD);
						 glPTDBeforegenus.addAll(glPTD);
						 // 
						 target.add(progressTrackingAdminDetailPageForm);
						 
						 }
					catch (Exception e) { e.printStackTrace(); }
					}

				@Override 
				public boolean isVisible()
					{
					//return !allPIs;
					return true;
					}
				
				
				/// issue 333
				@Override
				public Iterator getUserChoices(String input)
					{
					List<String> choices = new ArrayList();
					
					try
						{
						// issue 333
						//List<String> contactChoices  = clientService.allTrackingContacts(false);
						List<String> contactChoices  = processTrackingService.allTrackingPIs();
					    glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
					    List <String>  listPIs = new ArrayList <String> ();
						Map<String, String> map = new HashMap<String, String>();

						for (ProcessTrackingDetails ptd : glPTD)   
						    {
							String name = ptd.getExperiment().getProject().getClient().getLab();
							if (map.get(name) == null)
								{
								map.put(name, "");
								listPIs.add(name);      
								}
					    	
							} 
						Collections.sort(listPIs); 
					    
					    
					    
					    
					    for (String contact : listPIs) {
							if (contact.toUpperCase().contains(input.toUpperCase()))
								choices.add(contact);
							}
						}
					catch(IllegalStateException ie){  }
					
					return choices.iterator();
					
					} 
				};
			}
		 
		////////////////////////////////////////////////////////////////////////
		 
		 GrabContactLabelPanelTracking buildSearchByCAPanel(String id)
			{
			return new GrabContactLabelPanelTracking(id)
				{
				@Override
				protected void onSelect(String contact, AjaxRequestTarget target)
					{
					try   
						{
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
						glPTD = processTrackingService.addBlankLinksToPtdList (glPTD, false); 
				        dropDownHappening = false;
				        exTitle.add(new AttributeModifier("style", "display:none;"));
					    target.add(exTitle);
					    List <ProcessTrackingDetails> glPTDPI = new ArrayList <ProcessTrackingDetails> ();
					    for (int i=0; i<glPTD.size(); i++)
					    	{
					    	if (glPTD.get(i).getJobid().length() < 7)
					    		continue;
					    	//ptd.getExperiment().getProject().getContactPerson().getFullNameByLast()
					    	if (glPTD.get(i).getExperiment().getProject().getContactPerson().getFullNameByLast().contains(contact))
					    		glPTDPI.add(glPTD.get(i));	
					    	}
					         
					         
					 glPTD =  new ArrayList <ProcessTrackingDetails> ();
					 glPTD.addAll(glPTDPI);
					 glPTD = processTrackingService.addBlankLinksToPtdList (glPTD, false); 
					/////////////////////
					 allContacts = false;
					 target.add(allContactsCheckBox);
					 target.add(allPIsCheckBox);
					 ///////////////////
				     target.add(progressTrackingAdminDetailPage);
						}
					catch (Exception e) { e.printStackTrace(); }
					}
				
				
				
				@Override 
				public boolean isVisible()
					{
					return true;
					}
				
				// issue 333
				@Override
				public Iterator getUserChoices(String input)
					{
					List<String> choices = new ArrayList();
					
					try
						{
						// issue 333
						//List<String> contactChoices  = clientService.allTrackingContacts(false);
						List<String> contactChoices  = processTrackingService.allTrackingPIs();
					    glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp, upComing, genusLabel.getDefaultModelObjectAsString(),sampleTypeLabel.getDefaultModelObjectAsString());
					    List <String>  listPIs = new ArrayList <String> ();
						Map<String, String> map = new HashMap<String, String>();
						
						// issue 333
						for (ProcessTrackingDetails ptd : glPTD)   
						    {
							String name = ptd.getExperiment().getProject().getContactPerson().getFullNameByLast();
							if (map.get(name) == null)
								{
								map.put(name, "");
								listPIs.add(name);      
								}
					    	
							} 
						Collections.sort(listPIs); 
					    
					    
					    
					    
					    for (String contact : listPIs) {
							if (contact.toUpperCase().contains(input.toUpperCase()))
								choices.add(contact);
							}
						}
					catch(IllegalStateException ie){  }
					
					return choices.iterator();
					
					} 
				
				    
				
				
				};
			}
		 
		 
		 ///////////////////////////////////////////////////////////////////////
		 
		 
		 /////////////////////////////////////////////////////////
		 public Map <String, String> buildServiceRequestMap ()
			 {
			 Map <String, String> serviceRequestMap =  new HashMap<String, String>();
			 for (ProcessTrackingDetails ptd : processTrackingService.listProcTrackDetails())   
			 	 {	
				 serviceRequestMap.put(ptd.getExperiment().getExpID(),ptd.getExperiment().getServiceRequest());
			 	 }   
			 return serviceRequestMap;   
			 }
		 
		 public Map <String, String> produceCommentMap ()    
			{
			List <String> commentsList = new ArrayList <String> ();
			String commentsForExpAssay = "";
			String prevExp = "";
			String prevAssay = "";
			String lexp = "";
			String lassay = "";
			Map <String, String> commentStringMap =  new HashMap<String, String>();
             
			for (ProcessTrackingDetails lilPTD : glPTDforComments)
				{
			    if (lilPTD.getJobid().length() < 7) 	    	
			    	{
			    	        
			    	// issue 318
			    	// issue 326
			    	if (isExpandedMap.get(prevExp+ prevAssay) == null )
			    		isExpandedMap.put(prevExp+ prevAssay, "+");
			    	//else 
			    	//	isExpandedMap.put(prevExp+ prevAssay, isExpandedMap.get(prevExp+ prevAssay).equals("+") ? "-" :"+" );
			    	if (isExpandedMap.get(prevExp+ prevAssay).equals("+"))
			    		commentsForExpAssay = commentsForExpAssay.length() <= 35 ? commentsForExpAssay : commentsForExpAssay.substring(0, 35);
			    	commentStringMap.put(prevExp+ prevAssay, commentsForExpAssay);
			    	commentsForExpAssay = "";
			    	continue;
			    	}
			   
			    if (!StringUtils.isNullOrEmpty(lilPTD.getComments()) )
			    	{
			    	if (lilPTD.getComments().length() > 1)
			    		//commentsForExpAssay =	StringUtils.isNullOrEmpty(commentsForExpAssay) ? lilPTD.getComments() : commentsForExpAssay + " -> "  + lilPTD.getComments();	
			    		commentsForExpAssay =	StringUtils.isNullOrEmpty(commentsForExpAssay) ? lilPTD.getComments() : commentsForExpAssay + ( StringUtils.isNullOrEmpty(lilPTD.getComments().trim()) ? "" :  ( " -> "  + lilPTD.getComments())   ) ;
			    	}
				prevAssay = lilPTD.getAssay().getAssayId();
				prevExp = lilPTD.getExperiment().getExpID();		
				}

	    	//else 
	    	//	isExpandedMap.put(prevExp+ prevAssay, isExpandedMap.get(prevExp+ prevAssay).equals("+") ? "-" :"+" );
		  	if (isExpandedMap.get(prevExp+ prevAssay) == null )
	    		isExpandedMap.put(prevExp+ prevAssay, "+");  // issue 326
			if (isExpandedMap.get(prevExp+ prevAssay).equals("+"))
	    		commentsForExpAssay = commentsForExpAssay.length() <= 35 ? commentsForExpAssay : commentsForExpAssay.substring(0, 35);
		    commentStringMap.put(prevExp+ prevAssay, commentsForExpAssay);
			return commentStringMap;      
			}    
		 
		
		 
		 public Map <String, String> produceCommentMapForExpAssay (String expStr , String assayStr)    
			{
			//List <String> commentsList = new ArrayList <String> ();
			String commentsForExpAssay = "";
			String prevExp = "";
			String prevAssay = "";
			String lexp = "";
			String lassay = "";			
			//Map <String, String> commentStringMap =  new HashMap<String, String>();
			boolean hitmatch = false ;
			for (ProcessTrackingDetails lilPTD : glPTDforComments)
				{
				if ( 
					(lilPTD.getJobid().length() >= 7) &&
					(expStr.equals(lilPTD.getExperiment().getExpID()) &&  assayStr.equals(lilPTD.getAssay().getAssayId()) 
					))
					{
					hitmatch = true;
					if (!StringUtils.isNullOrEmpty(lilPTD.getComments()))						
						//commentsForExpAssay =	StringUtils.isNullOrEmpty(commentsForExpAssay) ? lilPTD.getComments() : commentsForExpAssay + " -> "  + lilPTD.getComments();
						commentsForExpAssay =	StringUtils.isNullOrEmpty(commentsForExpAssay) ? lilPTD.getComments() : commentsForExpAssay + ( StringUtils.isNullOrEmpty(lilPTD.getComments().trim()) ? "" :  ( " -> "  + lilPTD.getComments() )  ) ;
						//commentsForExpAssay =  commentsForExpAssay + " -> "  + lilPTD.getComments();
					}
				
				if (lilPTD.getJobid().length() < 7 && hitmatch) 	    	
			    	{
					// issue 326 fix....	
					if (isExpandedMap.get(expStr + assayStr).equals("+"))
						commentsForExpAssay = commentsForExpAssay.length() <= 35 ? commentsForExpAssay : commentsForExpAssay.substring(0, 35);	
					commentStringMap.put(expStr + assayStr, commentsForExpAssay);
					return commentStringMap;
			    	}
				}
			
			// issue 326
			if (isExpandedMap.get(expStr + assayStr).equals("+"))
	    		commentsForExpAssay = commentsForExpAssay.length() <= 35 ? commentsForExpAssay : commentsForExpAssay.substring(0, 35);	
			commentStringMap.put(expStr + assayStr, commentsForExpAssay);
			return commentStringMap;      
			}
		 
		 /////////////////////////////////////////////
		 ///// issue 350
		 /////////////////////////////////////////////
		 
		    
		 public Map <String, String> producebatchHighlightMap (List <ProcessTrackingDetails> glPTD)
		 	{	
			 Map<String, String> lbatchHighlightMap = new HashMap <String, String> (); 
			 for (ProcessTrackingDetails lptd:  glPTD)
				{
				if (lptd.getJobid().length()< 7)
					continue;
				if (edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(lptd.getAlternateName()))
					continue;
				String highlightTag = 	lbatchHighlightMap.get(lptd.getExperiment().getExpID() +lptd.getAssay().getAssayId() +  lptd.getAlternateName().substring(lptd.getAlternateName().lastIndexOf("-B")) );
				if ( highlightTag == null) 
					lbatchHighlightMap.put(lptd.getExperiment().getExpID() +lptd.getAssay().getAssayId() +  lptd.getAlternateName().substring(lptd.getAlternateName().lastIndexOf("-B")) , lptd.getProcessTracking().getTaskDesc());
				}
			 
			 
			 
			 return lbatchHighlightMap;
			 
		 	}
		 
			private AutoCompleteTextField newAjaxField(String id, int maxLenght, final String type) {
				final AutoCompleteTextField field = new AutoCompleteTextField(id, new Model("")) {

					@Override
					protected Iterator getChoices(String input) {
						if (Strings.isEmpty(input)) {
							return Collections.EMPTY_LIST.iterator();
						}
						if (type.equals("Genus"))
							return getGenusChoices(input);
						else
							return getSampleTypeChoices(input);
					}
				};
				field.add(StringValidator.maximumLength(maxLenght));
				return field;
			}   
		 
			private Iterator getGenusChoices(String input){
				List<String> choices = new ArrayList();
				//for (GenusSpecies gs : gsService.limitedGenusSpecies(input)) {
				/*for (GenusSpecies gs : processTrackingService.limitedGenusSpecies_tracking(input)) {
					final String gsName = gs.getGenusName();
					if (gsName.toUpperCase().contains(input.toUpperCase()))
						choices.add(gsName);*/
				
				// issue 394
				for (String gs : processTrackingService.limitedGenusSpecies_tracking(input)) {				     
					final String gsName = gs;
					if (gsName.toUpperCase().contains(input.toUpperCase()))
						choices.add(gsName);
				
				}
				return choices.iterator();
			}
			
			
			private Iterator getSampleTypeChoices(String input){
				List<String> choices = new ArrayList();
				/*for (SampleType st : sampleTypeService.getMatchingTypes(input)) {
					final String stName = st.getDescription();
					if (stName.toUpperCase().contains(input.toUpperCase()))
						choices.add(stName); */
				
				
				// issue 394
				for (String st : processTrackingService.getMatchingTypes_tracking(input)) {
				final String stName = st;   
				if (stName.toUpperCase().contains(input.toUpperCase()))
					choices.add(stName); 
				
				
				}
				return choices.iterator();
			}
			
			
			
			
			private Label newHiddenLabel(ProgressTrackingAdminDetailPageForm form, String id, AutoCompleteTextField field) {
				final Label label = new Label(id, field.getModel());
				label.setVisible(false);
				label.setOutputMarkupId(true);
				field.add(new AjaxFormSubmitBehavior(form, "change") {
					protected void onSubmit(AjaxRequestTarget target) {
						target.add(label);
					}

					@Override
					protected void onError(AjaxRequestTarget target) {
					}
				});
				return label;
			}
			
		    private void clearAndPopulateGenusAndSt ()
		    	{
		    	glPTDBeforest = new ArrayList <ProcessTrackingDetails>();
		    	glPTDBeforegenus = new ArrayList <ProcessTrackingDetails>();
		    	glPTDBeforest.addAll(glPTD);
		    	glPTDBeforegenus.addAll(glPTD);
		    	}
		 
	}
		}
