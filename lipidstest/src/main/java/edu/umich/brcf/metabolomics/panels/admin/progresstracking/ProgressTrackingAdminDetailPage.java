/*********************************
 * 
 * Created by Julie Keros Dec 1 2020
 */
package edu.umich.brcf.metabolomics.panels.admin.progresstracking;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

import com.mysql.jdbc.StringUtils;

import edu.umich.brcf.metabolomics.layers.domain.Compound;
import edu.umich.brcf.metabolomics.layers.service.CompoundService;
import edu.umich.brcf.metabolomics.layers.service.InventoryService;
import edu.umich.brcf.metabolomics.panels.admin.progresstracking.ProgressTrackingDefaultPage.ProgressTrackingDefaultForm;
import edu.umich.brcf.metabolomics.panels.lims.mixtures.MixtureInfo;
import edu.umich.brcf.metabolomics.panels.lims.project.ProjectDetail2;
import edu.umich.brcf.shared.layers.domain.Experiment;
import edu.umich.brcf.shared.layers.domain.ProcessTracking;
import edu.umich.brcf.shared.layers.domain.ProcessTrackingDetails;
import edu.umich.brcf.shared.layers.domain.Project;
import edu.umich.brcf.shared.layers.domain.Workflow;
import edu.umich.brcf.shared.layers.service.AliquotService;
import edu.umich.brcf.shared.layers.service.AssayService;
import edu.umich.brcf.shared.layers.service.ExperimentService;
import edu.umich.brcf.shared.layers.service.MixtureService;
import edu.umich.brcf.shared.layers.service.ProcessTrackingService;
import edu.umich.brcf.shared.layers.service.ProjectService;
import edu.umich.brcf.shared.layers.service.UserService;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabContactLabelPanelTracking;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabPILabelPanel;
import edu.umich.brcf.shared.panels.utilitypanels.experimentsearch.GrabPILabelPanelTracking;
import edu.umich.brcf.shared.util.StringParser;
import edu.umich.brcf.shared.util.comparator.ProgressTrackDetailsComparator;
import edu.umich.brcf.shared.util.utilpackages.ListUtils;
import edu.umich.brcf.shared.util.widgets.AjaxPIField;


public class ProgressTrackingAdminDetailPage extends WebPage
	{
	@SpringBean
	CompoundService compoundService;
	AjaxLink lnkResetAssignTo;    
	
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
	
	boolean didOnClose = false;
	boolean openingList = false;
	
	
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
	List<Compound> parentageList;
	ListView listViewProgressTracking; // issue 61
	ListView listViewWF;

	ProgressTrackingAdminDetailPage progressTrackingAdminDetailPage = this;
	EditProcessTrackingDetail editProcessTrackingDetail;
	ProgressTrackingDefaultPage progressTrackingDefaultPage;
	// itemList
	// issue 118
    boolean onHold = true;
    boolean inProgress = true;
    boolean completed = false;
    boolean inQueue = true; // issue 262
    boolean allPIs = true;
    boolean allContacts = true;
    boolean finishedExp = false;
    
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
    AjaxCheckBox allPIsCheckBox;
    AjaxCheckBox allContactsCheckBox;
    AjaxCheckBox finishedExpCheckBox; //issue 342
    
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
    AjaxButton lnkButton;
    AjaxButton deleteButton;     

    public ProgressTrackingAdminDetailPage(final String id) 
		{
		
    	
		add(progressTrackingAdminDetailPageForm = new ProgressTrackingAdminDetailPageForm("progressTrackingAdminDetailPageForm"));
		}

    
    public final class ProgressTrackingAdminDetailPageForm extends Form 
		{	
    	
    	String assignedTo ;
    	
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
    	    super.onBeforeRender();
    	    /// definitely
    	/*    String lilScript;
    	    lilScript = "var elemm = " + "document.getElementById('" + gExpAssay + "');"   + "document.getElementById('scrollContainer').style.overflow = \"hidden\";";
	    	Optional<AjaxRequestTarget> targetOptional = RequestCycle.get().find(AjaxRequestTarget.class);
	    	targetOptional.ifPresent(target ->target.appendJavaScript(lilScript));			
    		*/
    		}
    	       
    		public void onAfterRender()   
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
    	
    	    
    	//issue 328
    	 @Override
    	 public void renderHead( IHeaderResponse response)
    	     {
    		 String bigScript ;
    		 String lScript;
    		 bigScript = " document.getElementById('scrollContainer').scrollTop= sessionStorage.getItem(\"scrollPosition\");    document.getElementById('secondaryScroll').scrollTop= sessionStorage.getItem(\"scrollPosition2\"); ";
    		 lScript = "var elemm = " + "document.getElementById('" + gExpAssay + "');"   + "elemm.focus(); ";
    		 response.render(OnDomReadyHeaderItem.forScript( bigScript));  
    	     }      
		
    	 public ProgressTrackingAdminDetailPageForm (final String id)    
			{		
			super(id, new CompoundPropertyModel(procTracDetails ));	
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
			final ModalWindow modal2= new ModalWindow("modal2");
			modal2.setInitialWidth(1580);
	        modal2.setInitialHeight(600);
	        modal2.setWidthUnit("em");
	        modal2.setHeightUnit("em");   
	        // issue 290
	        /// issue 318
	        glPTDforComments = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, true, inQueue, false);
	        add (piDD = buildSearchByPIPanel("PIDropDown"));
	        add  (caDD = buildSearchByCAPanel("CADropDown")); 	
	        piDD.setOutputMarkupId(true);
	        caDD.setOutputMarkupId(true);
	        // issue 342
	        glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, completed, inQueue, false,piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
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
	    		            
	    		             	
	    				        target.add(progressTrackingAdminDetailPageForm);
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
					glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue,false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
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
	  
					glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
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
				glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
				target.add(progressTrackingAdminDetailPage);
				
				}
				});        
	     	
	    	add(inQueueCheckBox = new AjaxCheckBox("inQueue", new PropertyModel<Boolean>(this, "inQueue"))
			{
			public void onUpdate(AjaxRequestTarget target)
				{ 
				glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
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
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp);
						piDD.userNameField.clearInput();
						piDD.userNameField.setModelObject(null);
						piDD.feedback.setVisible(false);
						caDD.feedbackContact.setVisible(false);
						exTitle.add(new AttributeModifier("style", "display:none;"));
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
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp);
						caDD.userNameField.clearInput();
						caDD.userNameField.setModelObject(null);
						piDD.feedback.setVisible(false);
						caDD.feedbackContact.setVisible(false);
						exTitle.add(new AttributeModifier("style", "display:none;"));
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
					glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
					target.add(progressTrackingAdminDetailPage);  
					}
				});
	        add(new Label("titleLabel", "View/Edit Workflows"));        
	    	userNamesDD= new DropDownChoice("assignedTo", new PropertyModel<String>(this, "assignedTo"),   new ArrayList <String> ())
			    {
				
				}
				;			
			userNamesDD.setOutputMarkupId(true);
			add(userNamesDD);
			userNamesDD.setChoices(userService.allAdminNames(false));			
			userNamesDD.add(buildStandardFormComponentUpdateBehavior("change", "updateUser"));
			add(experimentDD = buildExperimentDropDown("experimentDropDown"));		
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
			
	        modal2.setWindowClosedCallback(new ModalWindow.WindowClosedCallback()
	        	{
	            public void onClose(AjaxRequestTarget target)
	            	{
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
	            	for ( ProcessTrackingDetails sPTD : lstPtdIncludingBelow)
	            		{            		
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
	            	for ( ProcessTrackingDetails sPTD : lstPtdIncludingBelow)
		        		{            		
		        		jobIDList.add(sPTD.getJobid());
		        		processTrackingService.initializeProcessKids(sPTD);
		        		}
	            	    
	            	// issue 298
	            	j=0;
	            	for (int i=0; i<glPTDAllExp.size(); i++)              
		        		{
		        		if (jobIDList.contains(glPTDAllExp.get(i).getJobid()))
		    				{  
		        			
		        			lPTD.add(i, lstPtdIncludingBelow.get(j));  
		        			j++;    
		    				}
		        		else    
		        			lPTD.add(i, glPTDAllExp.get(i));  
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
	        	}); 
	        	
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
	
			        add(listViewProgressTracking = new ListView("trackingDetail", new PropertyModel(this, "trackingListForExpAssay"))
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
						private  AjaxButton buildExpandCommentsButtonBlank(String id)    
							{
							AjaxButton lnkButton;
							lnkButton  = new AjaxButton (id)
							    {
							    @Override
							    public void onSubmit(AjaxRequestTarget target)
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
							AjaxButton commentExpandLinkButton;
							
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
									
							tddcomments	= new WebMarkupContainer("tddcomments")
									{
								
									};		
								 			
							listItem.add(tdContactWM)	;	
							listItem.add(tdServiceWM);
							listItem.add(tdSampleType);
							listItem.add(tdDescription);
							listItem.add(tdAssignedTo);
							listItem.add(tdDateStarted);
							listItem.add(tdDateCompleted);
							// issue 328
							listItem.add(tdCommentHeader);
							listItem.add(tddcomments);
							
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
								tddcomments.add(clabel8 = new Label("comments", new Model("--- "   )));
								tddcomments.setVisible(false);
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
			                tdDateStarted.add(new Label("dateStarted", new Model( procTracDetails.convertToDateString( procTracDetails.getDateStarted() ))));
			                tdDateCompleted.add(clabel7 = new Label("datecompleted", new Model( procTracDetails.convertToDateString( procTracDetails.getDateCompleted() ))));	
							/////listItem.add(new Label("assignedto", new Model( procTracDetails.getAssignedTo().getFullName())));
							
							tdAssignedTo.add(clabel6 = new Label("assignedto",   new Model( procTracDetails.getAssignedTo().getFullName())));
						// define	listItem.add(cLabel = new Label("comments", new Model(edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(procTracDetails.getComments()) ? "" : (  procTracDetails.getComments().length() > 20 ?  procTracDetails.getComments().substring(0,20) :  procTracDetails.getComments()          )    )));				
							/// issue 318 
						//	definte tdCommentHeader.add(new AttributeModifier("id", procTracDetails.getJobid()));
							
							tddcomments.add(cLabel = new Label("comments", new Model(edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(procTracDetails.getComments()) ? "" : (  procTracDetails.getComments().length() > 20 ?  procTracDetails.getComments().substring(0,20) :  procTracDetails.getComments()          )    )));			
							tddcomments.add(new AttributeModifier("id", procTracDetails.getJobid()));
							cLabel.setEscapeModelStrings(false);
							// issue 285			
							cLabel.add(AttributeModifier.replace("title",     edu.umich.brcf.shared.util.io.StringUtils.isEmptyOrNull(procTracDetails.getComments()) ? "" :   procTracDetails.getComments()       )); 
							listItem.add(new Label("status", new Model(procTracDetails.getStatus())));		
							listItem.add(editAjaxLink = buildLinkToEditTracking("editTrackingAdmin",procTracDetails,modal2));	
							listItem.add(deleteButton = buildLinkToDeleteTracking("deleteTrackingAdmin",procTracDetails,modal2));	
							editAjaxLink.add(editLabel = new Label("editLabel", new Model("edit")));
							deleteButton.add(deleteLabel = new Label("deleteLabel", new Model("delete")));
							deleteLabel.setEscapeModelStrings(false);
							expAssayStr = procTracDetails.getExperiment().getExpID() + procTracDetails.getAssay().getAssayId() ;
							indexForDetail++;
							}                
						});	
			       
			        
	    	        }   ////////////// /////// end of constructor ProgressTrackingAdminDetailPage    
	         
	           /// end of wf
    	////////////////////////////////////////////////////////////
	
	
	
	private  AjaxButton buildExpandCommentsButton(String id, String expID, String assayId)    
	{
	
	lnkButton  = new AjaxButton (id)
	    {
	    @Override
	    public void onSubmit(AjaxRequestTarget target)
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
				modal1.setPageCreator(new ModalWindow.PageCreator()
					{
					public Page createPage() {   return setPage(id, modal1, ptd);   }
					});	
				    	modal1.show(target); 
				    	callingLink = "editTrackingDetails";
				    	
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

	private AjaxButton buildLinkToDeleteTracking(final String id, final ProcessTrackingDetails ptd, final ModalWindow modal1 ) 
		{
		// issue 39
		 AjaxButton lnkbtn =  new AjaxButton (id)
			{		
			@Override
			public void onSubmit(AjaxRequestTarget target)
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
		    	    	glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp) ;
		    	    	target.add(userNamesDD);      
		    	    			        	    	
		    	    	target.add(completedCheckBox);
		    	    	target.add(progressTrackingAdminDetailPage);
		    	    	break;    
		    	    case "updateStatus" : 
		    	    	target.add(progressTrackingAdminDetailPage);
		    	    	break;   
		    	    case "updateInProgress" :
		    	    	glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, true, true, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
		    	    	target.add(progressTrackingAdminDetailPage);
		    	    	// issue 273
		    	    case "updateExperiment" :            
		    	    	assayDescID = null; // issue 290   
		    	    	// issue 333
		    	    	// issue 333
				    	glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false,piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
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
		    	    	target.add(assayDescDD);
		    	    	target.add(progressTrackingAdminDetailPage);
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
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(),   caDD.userNameField.getDefaultModelObjectAsString(), finishedExp);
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
				 investigatorContactMap.put(ptd.getExperiment().getExpID(),ptd.getExperiment().getProject().getClient().getLab() + ";"  +  "<br>" + ptd.getExperiment().getProject().getContactPerson().getFullNameByLast() );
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
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false  , null, null, finishedExp);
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
					    glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp);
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
						glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp);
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
					    glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), true, assignedTo, false, inProgress, onHold, completed, inQueue, false, null, null, finishedExp);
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
		 
		 
	}
		}
