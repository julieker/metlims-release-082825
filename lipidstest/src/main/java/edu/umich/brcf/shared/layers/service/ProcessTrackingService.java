// Created by Julie Keros Aug 20 2022 for LIMS tracking issue 
package edu.umich.brcf.shared.layers.service;


import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import org.springframework.transaction.annotation.Transactional;

import edu.emory.mathcs.backport.java.util.Collections;
import edu.umich.brcf.metabolomics.layers.domain.GenusSpecies;
import edu.umich.brcf.shared.layers.dao.AssayDAO;
import edu.umich.brcf.shared.layers.dao.ExperimentDAO;
import edu.umich.brcf.shared.layers.dao.ProcessTrackingDAO;
import edu.umich.brcf.shared.layers.dao.UserDAO;
import edu.umich.brcf.shared.layers.domain.Assay;
import edu.umich.brcf.shared.layers.domain.DefaultTrackingTasks;
import edu.umich.brcf.shared.layers.domain.Experiment;
import edu.umich.brcf.shared.layers.domain.ProcessTracking;
import edu.umich.brcf.shared.layers.domain.ProcessTrackingDetails;
import edu.umich.brcf.shared.layers.domain.User;
import edu.umich.brcf.shared.layers.domain.Workflow;
import edu.umich.brcf.shared.layers.dto.ProcessDefaultDTO;
import edu.umich.brcf.shared.layers.dto.ProcessTrackingDTO;
import edu.umich.brcf.shared.layers.dto.ProcessTrackingDetailsDTO;
import edu.umich.brcf.shared.util.io.StringUtils;
import edu.umich.brcf.shared.util.utilpackages.DateUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

@Transactional(rollbackFor = Exception.class)
public class ProcessTrackingService 
    {	
	
	ProcessTrackingDAO processTrackingDao;
	UserDAO userDao;
	ExperimentDAO experimentDao;
	AssayDAO assayDao;
	List <ProcessTrackingDetails> ptdBatchList = new ArrayList <ProcessTrackingDetails> ();
    
	// issue 262
	public void deleteTrackingDetails (String jobid)
		{
		processTrackingDao.deleteTrackingDetails(jobid);
		}
		
	public void setExperimentDao(ExperimentDAO experimentDao) 
	    {
		this.experimentDao = experimentDao;
	    }

	public ExperimentDAO getExperimentDao()
	    {
		return experimentDao;
		}
	
	public void setUserDao(UserDAO userDao) 
	    {
		this.userDao = userDao;
	    }

	public UserDAO getUserDao()
	    {
		return userDao;
		}
	
	public void setAssayDao(AssayDAO assayDao) 
	    {
		this.assayDao = assayDao;
	    }

	public AssayDAO getAssayDao()
	    {
		return assayDao;
		}
	
	
	public List <Object[]> grabSampleTypeStringFromList(String expID, String wfID )
		{
		return processTrackingDao.grabSampleTypeStringFromList(expID, wfID );
		}
	
	public String grabSampleType(String wfID, String expID)
		{
		return processTrackingDao.grabSampleType(wfID, expID);
		}
	
	// issue 290
	public String grabSampleType( String expID)
		{
		return processTrackingDao.grabSampleType( expID);
		}
	
	// issue 290
	public Map <String, String> grabAllSampleTypes( )
		{
		return processTrackingDao.grabAllSampleTypes();
		}
	
	
	public String grabMinDateStarted(String wfID)
		{
		return  processTrackingDao.grabMinDateStarted(wfID);		
		}
	
	public String existsOnHold(String wfID)
		{
		return processTrackingDao.existsOnHold(wfID);
		}	
	
	public ProcessTrackingDetails loadById(String jobid)
		{		
		return processTrackingDao.loadById(jobid);
		}
	
	public List<ProcessTrackingDetails> loadByAssignedTo(String assignedTo)
		{
		return processTrackingDao.loadByAssignedTo(assignedTo);
		}
	
	public List<ProcessTrackingDetails> loadAllTasksAssigned()
		{
		return processTrackingDao.loadAllTasksAssigned();
		}
	public List<ProcessTrackingDetails> loadAllTasksAssigned(String expId, String assayDescId, boolean allExpAssay, String assignedTo)
		{
		return processTrackingDao.loadAllTasksAssigned(expId,assayDescId, allExpAssay, assignedTo);
		}
	
	public List<ProcessTrackingDetails> loadAllTasksAssigned(String expId, String assayDescId, boolean allExpAssay, String assignedTo, boolean isCurrent, boolean isInProgress, boolean isOnHold)
		{
		return processTrackingDao.loadAllTasksAssigned(expId,assayDescId, allExpAssay, assignedTo, isCurrent, isInProgress, isOnHold);
		}
	
	// issue 290
	// issue 298
	public List<ProcessTrackingDetails> loadAllTasksBelowEditedExperiment(String expId, String assayDescId , int detailOrder,  String assignedTo)
		{
		return processTrackingDao.loadAllTasksBelowEditedExperiment(expId, assayDescId, detailOrder,  assignedTo);
		}
	
	
	public List<ProcessTrackingDetails> loadAllTasksAssigned(String expId, String assayDescId, boolean allExpAssay, String assignedTo, boolean isCurrent, boolean isInProgress, boolean isOnHold, boolean isCompleted, boolean isInQueue, boolean isGant)
		{
		return processTrackingDao.loadAllTasksAssigned(expId,assayDescId, allExpAssay, assignedTo, isCurrent, isInProgress, isOnHold, isCompleted, isInQueue, isGant);
		}   
	
	/// issue 333
	public List<ProcessTrackingDetails> loadAllTasksAssigned(String expId, String assayDescId, boolean allExpAssay, String assignedTo, boolean isCurrent, boolean isInProgress, boolean isOnHold, boolean isCompleted, boolean isInQueue, boolean isGant, String pInput, String cInput)
		{
		return processTrackingDao.loadAllTasksAssigned(expId,assayDescId, allExpAssay, assignedTo, isCurrent, isInProgress, isOnHold, isCompleted, isInQueue, isGant, pInput, cInput);
		} 
	
	// issue 342
	public List<ProcessTrackingDetails> loadAllTasksAssigned(String expId, String assayDescId, boolean allExpAssay, String assignedTo, boolean isCurrent, boolean isInProgress, boolean isOnHold, boolean isCompleted, boolean isInQueue, boolean isGant, String pInput, String cInput, boolean finishedExps)
		{
		List<ProcessTrackingDetails> glPTD = processTrackingDao.loadAllTasksAssigned(expId,assayDescId, allExpAssay, assignedTo, isCurrent, isInProgress, isOnHold, isCompleted, isInQueue, isGant, pInput, cInput);
		glPTD = grabNonFinishedProjects(finishedExps, glPTD);
		return glPTD;
		} 
	
	
	// issue 342
	// issue 355
	public List<ProcessTrackingDetails> loadAllTasksAssigned(String expId, String assayDescId, boolean allExpAssay, String assignedTo, boolean isCurrent, boolean isInProgress, boolean isOnHold, boolean isCompleted, boolean isInQueue, boolean isGant, String pInput, String cInput, boolean finishedExps, boolean upComing)
		{
		List<ProcessTrackingDetails> glPTD = processTrackingDao.loadAllTasksAssigned(expId,assayDescId, allExpAssay, assignedTo, isCurrent, isInProgress, isOnHold, isCompleted, isInQueue, isGant, pInput, cInput, upComing);
		if (!isGant)
			glPTD = grabNonFinishedProjects(finishedExps, glPTD);
		return glPTD;
		} 
	
	// issue 394
	public List<ProcessTrackingDetails> loadAllTasksAssigned(String expId, String assayDescId, boolean allExpAssay, String assignedTo, boolean isCurrent, boolean isInProgress, boolean isOnHold, boolean isCompleted, boolean isInQueue, boolean isGant, String pInput, String cInput, boolean finishedExps, boolean upComing, String genus, String sampleTypestr)
	{
		List<ProcessTrackingDetails> glPTD = processTrackingDao.loadAllTasksAssigned(expId,assayDescId, allExpAssay, assignedTo, isCurrent, isInProgress, isOnHold, isCompleted, isInQueue, isGant, pInput, cInput, upComing, genus, sampleTypestr);
		if (!isGant)
			glPTD = grabNonFinishedProjects(finishedExps, glPTD);
		return glPTD;
	} 

	
	// issue 342
	 public List<String> loadFinishedExperiments ()
		{	
		 return processTrackingDao.loadFinishedExperiments ();
		}
	
	// issue 318
	public Map <String, String> populateAssayShortHandMap()
		{
		return processTrackingDao.populateAssayShortHandMap();
		
		}
	
	// issue 387 
	public Map <String, String> populateAssignedToFullNameMap()
		{
		return processTrackingDao.populateAssignedToFullNameMap();	
		}
	
	// issue 298
	public List<ProcessTrackingDetails> addBlankLinksToPtdList (List<ProcessTrackingDetails> ptdListWF, boolean isGantt)
 		{
        return processTrackingDao.addBlankLinksToPtdList (ptdListWF,isGantt );
 		}
	
	// issue 262
	public Map <String, String> createSampleTypeStringMapFromList ()
	 	{
		 return processTrackingDao.createSampleTypeStringMapFromList();
	 	}
	
	// issue 394
	public Map <String, String> createGenusStringMapFromList ()
	 	{
		 return processTrackingDao.createGenusStringMapFromList();
	 	}
	
	
	 public List<Object []> loadTasksAssignedForUser(String email)
	    {
		return processTrackingDao.loadTasksAssignedForUser(email);
		}
	 
	 public List<Object []> listExpAssay()
	    {
		return processTrackingDao.listExpAssay();
		}
	 
	 public List<Object []> listExpAssayExp(String expId)
	 	{
		return processTrackingDao.listExpAssayExp(expId);
	 	}
	 
	 public List<ProcessTrackingDetails> listProcTrackDetails()
	 	{
		 return processTrackingDao.listProcTrackDetails();
	 	}
	 	 
	 public List<Object []> loadTasksAssignedForExp(String expid)
	    {
		return processTrackingDao.loadTasksAssignedForExp(expid);
		}
	 
	 public List<Object []> loadTasksAssignedForExpAndAssay(String expid, String assayId)
	    {
		return processTrackingDao.loadTasksAssignedForExpAndAssay(expid, assayId);
		}
	 	
	 // issue 287
	public List<String> loadAllWFsAssigned(String expID, String assayID)
		{
		return processTrackingDao.loadAllWFsAssigned(expID, assayID);
		}
	
	public List<Object []> loadAllDefaultTasksAssigned(String wfDesc)
		{
		return processTrackingDao.loadAllDefaultTasksAssigned(wfDesc);
		}
	
	
	public List<ProcessTracking> loadAllTasks()
		{
		return processTrackingDao.loadAllTasks();
		}	
	
	public List<String> allTaskDesc()
		{
		return processTrackingDao.allTaskDesc();
		}
	
	
	// issue 61	
	public ProcessTrackingDAO getProcessTrackingDao()
		{
		return processTrackingDao;
		}
	
	public void setProcessTrackingDao(ProcessTrackingDAO processTrackingDao) 
		{
		this.processTrackingDao = processTrackingDao;
		}
	
	// issue 210 
	public void saveDefaultDTOs (List <ProcessTrackingDetailsDTO> arrayDTO)
		{
		saveDefaultDTOs (arrayDTO, false);
		}
	
	 public List <String>  numBatchFactors (String expID, String assayID)
		{
		return processTrackingDao.numBatchFactors (expID, assayID);
		}
	
	public void saveDefaultDTOs (List <ProcessTrackingDetailsDTO> arrayDTO, boolean modifyDefault)
		{
		User user = null;
		Workflow workflow = null;
		int idxorder = 1;
		Map<String, ProcessTrackingDetailsDTO> mapDTO = new HashMap<String, ProcessTrackingDetailsDTO> ();
		Map<String, String> mapAssay = new HashMap<String, String> ();
		Map<String, String> mapExperiment = new HashMap<String, String> ();
		List <String> batchFactors = new ArrayList <String> ();
		ProcessDefaultDTO dtoDefault = new ProcessDefaultDTO();
		List <String>  dtoKeyList = new ArrayList <String> ();
		int numberRepeatableFactors = 0;
		List <String> listOfTasks = new ArrayList <String> ();
		listOfTasks.addAll(processTrackingDao.allTaskDesc());
		Map<String, String> mapAssayBatch = new HashMap<String, String> ();
		Map<String, String> mapIsBatch = new HashMap<String, String> ();
		try
		    {
            
			int ii = 0;		
			 
	
		    	
			String prevexp = "";
			String prevassay = "";
			
			List <ProcessTrackingDetailsDTO>  arrayDto1 = new ArrayList <ProcessTrackingDetailsDTO> ();
			List <ProcessTrackingDetailsDTO>  arrayDto2r = new ArrayList <ProcessTrackingDetailsDTO> ();
			
			// issue 344
			for (ProcessTrackingDetailsDTO dto : arrayDTO)
				{
			     mapAssay.put(dto.getAssayID(), "0");	   	     
				}      
			
			for (ProcessTrackingDetailsDTO dto : arrayDTO)
				{
				mapExperiment.put(dto.getExpID(), "0");		     
				} 
			
			for (Map.Entry<String, String> entexp : mapExperiment.entrySet()) 
	    		{
				for (Map.Entry<String, String> entry : mapAssay.entrySet()) 
			    	{
					batchFactors =  numBatchFactors(entexp.getKey(), entry.getKey());				   
			    	if (batchFactors.size() > 0)
			    		mapIsBatch.put(entry.getKey(), "1");
			    	}
	    		}
			// issue 344
			for (ProcessTrackingDetailsDTO dto : arrayDTO)
				{
				if (mapIsBatch.size() == 0)
					break;
				// issue 347
				if ( ( dto.getWfID().contains("Untargeted") ||  dto.getWfID().contains("Central Carbon") )  && dto.getWfID().contains(">100")    &&  ( dto.getTaskDesc().contains("Prepare LC-MS for Sample") || dto.getTaskDesc().toLowerCase().contains("samples reconned") 
						    ||   dto.getTaskDesc().toLowerCase().contains("instrument runs") ||  dto.getTaskDesc().contains("Unnamed data analysis")   ||  (dto.getTaskDesc().contains("Named data analysis")  && !dto.getTaskDesc().contains("CompoundMatch")     ) ))
				
					{    
					// issue 344
					mapDTO.put(dto.getTaskDesc() + dto.getAssayID() , dto);
					if (!dtoKeyList.contains(dto.getTaskDesc() + dto.getAssayID()))
						dtoKeyList.add (dto.getTaskDesc() + dto.getAssayID());
					mapAssayBatch.put(dto.getExpID() + dto.getAssayID(), "0");
					}
				// issue 347 
				// issue 374
				if ( ( dto.getWfID().contains("Untargeted") ||  dto.getWfID().contains("Central Carbon") )  && dto.getWfID().contains(">100")    &&  ( dto.getTaskDesc().contains("Prepare LC-MS for Sample") || dto.getTaskDesc().toLowerCase().contains("samples reconned") || dto.getTaskDesc().contains("Named Data - Complete Library")
					    ||   dto.getTaskDesc().toLowerCase().contains("instrument runs") ||  dto.getTaskDesc().contains("Unnamed data analysis") || dto.getTaskDesc().contains("Named Data - Custom PCDL")  ||  (dto.getTaskDesc().contains("Named data analysis")  && !dto.getTaskDesc().contains("CompoundMatch")     ) ))
				    {
					//dto.setTaskDesc(dto.getTaskDesc() + "-B1");
					// issue 344
					dto.setAlternateName(dto.getTaskDesc() + "-B1");  
					if (!listOfTasks.contains(dto.getTaskDesc()) && !StringUtils.isEmptyOrNull(dto.getTaskDesc()))	        
						{
						ProcessTracking pt  = ProcessTracking.instance(null, dto.getTaskDesc() );
						processTrackingDao.createTask(pt);   
						}
				    }   
				         
				
				}    
	
			int indexx = 0;
			int vDetailOrder = 0;
			String strJobNumber = "";
			String jobDescAndAssayID = "";
			int theGoldenDetailOrder = 0;
			
			   
			///////////////////////////////////////////////////////////////////////////////
		
			//if (!modifyDefault)  
			//	{
			// issue 344
				for (Map.Entry<String, String> entexp : mapExperiment.entrySet()) 
			    	{
					if (mapIsBatch.size() == 0)
						break;
					for (Map.Entry<String, String> entry : mapAssay.entrySet()) 
					    {
						if (mapAssayBatch.get(entexp.getKey() + entry.getKey()) == null)
							continue;
						batchFactors =  numBatchFactors(entexp.getKey(), entry.getKey());				   
						numberRepeatableFactors=0;
						Calendar firstBatchCalendar = Calendar.getInstance();
						String firstBatchDatestr = "";
						  for (String ldto : dtoKeyList ) 
						  	    {      
							    if (!ldto.contains(entry.getKey()))
						  	    //if (!ldto.replace("-B1", "").contains(entry.getKey()))	
						  	    	continue;
						     	    jobDescAndAssayID = ldto;
						     	    numberRepeatableFactors++;
						   	    }	    
					   	 
						  
					indexx = 0;       
					    for (ProcessTrackingDetailsDTO dto : arrayDTO)
					    	{
					    	if ( (dto.getTaskDesc() + dto.getAssayID()).equals(jobDescAndAssayID))    
					    		{
					    		firstBatchDatestr = dto.getDateStarted();
					    		firstBatchCalendar.setTime(new Date(firstBatchDatestr));
					    		break; 
					    		}
					    	indexx++;     
					    	} 
					    theGoldenDetailOrder = arrayDTO.get(indexx).getDetailOrder();
					    theGoldenDetailOrder++;   
					    int numFirstBatch = 0;
					    
					    
					    for (int i = indexx + 1;  i<arrayDTO.size() ; i++)
					    	{  
					    	if (arrayDTO.get(i).getAssayID().equals(entry.getKey()))
					    	    {
					            // issue 374
					    	    if (arrayDTO.get(i).getTaskDesc().contains("Named Data - Complete Library") || arrayDTO.get(i).getTaskDesc().contains("Named Data - Custom PCDL"))
					    	    	{
					    	    	arrayDTO.get(i).setDetailOrder(theGoldenDetailOrder);
					    	    	
					    	    	firstBatchCalendar.add(Calendar.DAY_OF_MONTH,  1);
					    	    	SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
					    	    	arrayDTO.get(i).setDateStarted(sdf.format(firstBatchCalendar.getTime()));
					    	    	theGoldenDetailOrder ++ ;
					    	    	numFirstBatch++;
					    	    	}
					    	    // issue 374
					    	    if (arrayDTO.get(i).getTaskDesc().contains("Named Data - Custom PCDL"))
					    	        {
					    	    	dtoKeyList.add (arrayDTO.get(i).getTaskDesc() + arrayDTO.get(i).getAssayID());
					    	    	mapDTO.put(arrayDTO.get(i).getTaskDesc() + arrayDTO.get(i).getAssayID() , arrayDTO.get(i));
					    	    	numberRepeatableFactors++;
					    	        }
					    	    }   
				
					    	}             
			   		   
					    // issue 344 Named Data - Custom PCDL
			   		    
					    /********************** for (int i = indexx + 1;  i<arrayDTO.size() ; i++)
					    	{  
					    	if (arrayDTO.get(i).getAssayID().equals(entry.getKey()))
					    	    {
					 
					    	    if (arrayDTO.get(i).getTaskDesc().contains("Named Data - Custom PCDL"))
					    	    	{
					    	    	System.out.println("here is arraydtoeverybatch original detail order:" + arrayDTO.get(i).getDetailOrder());
					    	    	arrayDTO.get(i).setDetailOrder(theGoldenDetailOrder);
					    	    	System.out.println("here is arraydtoeverybatch after detail order:" + arrayDTO.get(i).getDetailOrder());
					    	    	theGoldenDetailOrder ++ ;
					    	    	
					    	    	// issue 144 insert everybatch 
					    	    	
					    	    	dtoKeyList.add (arrayDTO.get(i).getTaskDesc() + arrayDTO.get(i).getAssayID());
					    	    	mapDTO.put(arrayDTO.get(i).getTaskDesc() + arrayDTO.get(i).getAssayID() , arrayDTO.get(i));
					    	    	numFirstBatch++;
					    	    	// issue 344 make sure number of repeatable factors is increased with Named Data - Custom PCDL
					    	    	numberRepeatableFactors++;
					    	    	}      
					    	    }   
				   
					    	} ***********************************/
					    
					     
					    // issue 374
					    for (int i = indexx + 1;  i<arrayDTO.size() ; i++)
				    		{  
					    	if (arrayDTO.get(i).getAssayID().equals(entry.getKey()))
					    	    {
					    		if (arrayDTO.get(i).getTaskDesc().contains("Named Data - Complete Library") || arrayDTO.get(i).getTaskDesc().contains("Named Data - Custom PCDL"))
					    			{
					    			numFirstBatch = 0;
					    			continue;
					    			}    
					    		arrayDTO.get(i).setDetailOrder(arrayDTO.get(i).getDetailOrder() + ((batchFactors.size()-1) * numberRepeatableFactors) + numFirstBatch   );
					    	    }   
			
				    		} 
					                 
						 int lidx = 0;
					    //// insert stuff in 
						 batchFactors =  numBatchFactors(entexp.getKey(), entry.getKey());
						 ProcessTrackingDetailsDTO lilDto = new ProcessTrackingDetailsDTO  ();
						 int ldetorder = 0; 
						 int batchInt = 1;
						 String newStartDate = "";
						 int idxStartDate = 0;
						 Calendar thestartDateCalender = Calendar.getInstance();
						 Calendar afterBatchStartDateCalendar = Calendar.getInstance();
						 int afterBatchDetailOrder = 0;
						
					for (int i = 0; i< (batchFactors.size() -1)  ; i++)
						  	{	
						     batchInt++;   
							 for (String lildtostring: dtoKeyList )
							 	{
								
								if (!lildtostring.contains(entry.getKey()))
									continue;
							    idxStartDate ++;		
								ProcessTrackingDetailsDTO theonePDTO = new ProcessTrackingDetailsDTO();								
								/////////////////////////////////////////////////////////			
								    
							/*	if (idxStartDate==1)
									{
									
									newStartDate= mapDTO.get(lildtostring).getDateStarted();
									thestartDateCalender.setTime(new Date(newStartDate));
									thestartDateCalender.add(Calendar.DAY_OF_MONTH, batchFactors.size()+ 1);
									}
								else 
									{
									thestartDateCalender.add(Calendar.DAY_OF_MONTH,  1);
									}     
								*/
								      
								firstBatchCalendar.add(Calendar.DAY_OF_MONTH,  1);
								SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
								theonePDTO.setDateStarted(sdf.format(firstBatchCalendar.getTime()));
								
								////////////////////////////////////////////////////////
								theonePDTO.setAssayID(mapDTO.get(lildtostring).getAssayID());
								theonePDTO.setAssignedTo(mapDTO.get(lildtostring).getAssignedTo());
								theonePDTO.setComments(mapDTO.get(lildtostring).getComments());
								theonePDTO.setDateCompleted(mapDTO.get(lildtostring).getDateCompleted());
								theonePDTO.setDateCompletedDP(mapDTO.get(lildtostring).getDateCompletedDP());
								theonePDTO.setDateOnHold(mapDTO.get(lildtostring).getDateOnHold());
								theonePDTO.setDateOnHoldDP(mapDTO.get(lildtostring).getDateOnHoldDP());
								
								theonePDTO.setDaysExpected(mapDTO.get(lildtostring).getDaysExpected());
								theonePDTO.setDetailOrder(theGoldenDetailOrder);
								    
								theonePDTO.setExpID(mapDTO.get(lildtostring).getExpID());
								theonePDTO.setStatus(mapDTO.get(lildtostring).getStatus());
								theonePDTO.setTaskDesc(mapDTO.get(lildtostring).getTaskDesc());
								theonePDTO.setTrackingId(mapDTO.get(lildtostring).getTrackingId());
								theonePDTO.setWfID(mapDTO.get(lildtostring).getWfID());

								////////////////////////////////////////////////////
														
								theonePDTO.setTaskDesc(theonePDTO.getTaskDesc());
								theonePDTO.setAlternateName(theonePDTO.getTaskDesc() + "-B" + batchInt);
								afterBatchDetailOrder = theonePDTO.getDetailOrder();
								afterBatchStartDateCalendar.setTime(new Date(theonePDTO.getDateStarted())); 
							
								
								arrayDTO.add(theonePDTO);
								theGoldenDetailOrder++;
								    
								lidx++;       
							 	}   
						  	 }  	    
					     // issue 344 date after batch    
					    for (int i = indexx + 1;  i<arrayDTO.size() ; i++)
					    	{  
					    	if (arrayDTO.get(i).getAssayID().equals(entry.getKey()))
					    	    {
					 
					    	    if (arrayDTO.get(i).getDetailOrder() > afterBatchDetailOrder)
					    	    	{
					    	    	afterBatchStartDateCalendar.add(Calendar.DAY_OF_MONTH,  1);
					    	    	SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
									arrayDTO.get(i).setDateStarted(sdf.format(afterBatchStartDateCalendar.getTime()));
					    	    	}
					    	    }   				
					    	}

					    }    
					
			    	}	          
				//}
			///////////////////////////////////////////////////////////////////////////////
		
			 
			// issue 344   
			
		
			for (ProcessTrackingDetailsDTO dto : arrayDTO)   
				{
				// issue 344    
			
				
				
				user = userDao.loadUserByFullName(dto.getAssignedTo());
				//Workflow workflow = new Workflow();
				
				workflow  = processTrackingDao.loadByIdWF(processTrackingDao.grabWfIDFromDesc(dto.getWfID()) );
				
				Assay a = assayDao.loadAssayByID(dto.getAssayID());
				///////if (modifyDefault)
				//////	dto.setDetailOrder(idxorder);
				save (dto, user, workflow , a, batchFactors);   
				prevassay = dto.getAssayID();
				prevexp = dto.getExpID();      
				idxorder++;
				}
			
				if (modifyDefault)
					processTrackingDao.deleteDefault(grabWfIDFromDesc(arrayDTO.get(0).getWfID()));	
				dtoDefault = new ProcessDefaultDTO ();
				if (modifyDefault)
					{
					idxorder = 1;
					for (ProcessTrackingDetailsDTO dto : arrayDTO)
						{
						user = userDao.loadUserByFullName(dto.getAssignedTo());
						doModifyDefault (  dtoDefault,  user, workflow, dto, idxorder);
						idxorder++;
						}
					}
				//User user =  userDao.loadUserByFullName(processTrackingDetailsDTO.getAssignedTo());	
			
		    }
		catch (Exception e)
			{
			e.printStackTrace();	
			}
		}
	// issue 210
	
	/* public ProcessTrackingDetails save (ProcessTrackingDetailsDTO dto, User user, Workflow w, Assay a)
		{
		return save ( dto, user,null, a);
		
		}*/
	
	public List<String> allAssayNamesForExpIdInTracking (String eid, boolean skipAbsciex)
		{
		return processTrackingDao.allAssayNamesForExpIdInTracking(eid, skipAbsciex);
		}
	
	public String grabTaskIdFromDesc (String s)
		{
		return processTrackingDao.grabTaskIdFromDesc(s);
		}
	
	public String grabWfIDFromDesc(String taskDesc)
		{
		return  processTrackingDao.grabWfIDFromDesc( taskDesc);
		
		}
	public Workflow loadByIdWF(String wfID)
		{
	//	
		
		return processTrackingDao.loadByIdWF(wfID);
		}
		
	// issue 210 
	public  DefaultTrackingTasks doModifyDefault ( ProcessDefaultDTO dto, User user, Workflow workflow, ProcessTrackingDetailsDTO dtoDetails, int idxorder)
		{
		dto.setTaskID(processTrackingDao.grabTaskIdFromDesc(dtoDetails.getTaskDesc()));
		//dto.setAssignedTo(dtoDetails.getAssignedTo());
		dto.setAssignedTo(user.getId());
		dto.setTaskOrder(idxorder);
		//dto.setTaskOrder(dto.getTaskOrder());
		/////////////dto.setTaskOrder(dtoDetails.getDetailOrder());
		dto.setWfId(dtoDetails.getWfID());		
		ProcessTracking pt = processTrackingDao.loadByPTbyTaskID(dto.getTaskID());
		DefaultTrackingTasks dtt = DefaultTrackingTasks.instance( dto.getDefaultTaskId(), pt,  user, workflow,   dto.getTaskOrder()        );	
		try
			{	
			// issue 344
			if (StringUtils.isEmptyOrNull(dtoDetails.getAlternateName()) || ( dtoDetails.getAlternateName().length()>3 &&   dtoDetails.getAlternateName().substring(dtoDetails.getAlternateName().length()-3).equals("-B1")))   
				processTrackingDao.createDefaultTrackingTasks (dtt)	;	   			
			}
		catch (Exception e)
			{
			e.printStackTrace();	
			}
		return null;
		}
	   
	// issue 344
	public  ProcessTrackingDetails save (ProcessTrackingDetailsDTO dto, User user, Workflow workflow, Assay a)
		{
	    return save(dto, user, workflow, a, null);
		}
	
	// issue 344
	public  ProcessTrackingDetails save (ProcessTrackingDetailsDTO dto, User user, Workflow workflow, Assay a, List <String> batchFactors)
    	{
		try
			{
			
			String taskid = processTrackingDao.grabTaskIdFromDesc(dto.getTaskDesc());
			
			ProcessTracking pt = processTrackingDao.loadByPTbyTaskID(taskid);             
		    if (pt.getDaysRequired() == null)
		    	pt.setDaysRequired(1);
			Experiment experiment = StringUtils.isEmptyOrNull(dto.getExpID()) ? null : experimentDao.loadById(dto.getExpID()) ;
		  //  ProcessTrackingDetails ptd  = ProcessTrackingDetails.instance(dto.getJobID(), pt, dto.getDateStarted() == null ? null : DateUtils.calendarFromDateStr(dto.getDateStarted()),  dto.getDateCompleted() == null ? null : DateUtils.calendarFromDateStr(dto.getDateCompleted()), dto.getComments(),  user, DateUtils.calendarFromDateStr(dto.getDateAssigned()) , experiment, workflow, dto.getStatus(), a, dto.getDaysExpected() , dto.getDetailOrder(), dto.getDateOnHold() == null ? null : DateUtils.calendarFromDateStr(dto.getDateOnHold()));	
			// issue 277
		//	ProcessTrackingDetails ptd  = ProcessTrackingDetails.instance(dto.getJobID(), pt, dto.getDateStarted() == null ? null : DateUtils.calendarFromDateStr(dto.getDateStarted()),  dto.getDateCompleted() == null ? null : DateUtils.calendarFromDateStr(dto.getDateCompleted()), dto.getComments(),  user, null , experiment, workflow, dto.getStatus(), a, dto.getDaysExpected() , dto.getDetailOrder(), dto.getDateOnHold() == null ? null : DateUtils.calendarFromDateStr(dto.getDateOnHold()));
			// issue 287
			// issue 303
			
			// issue 344 bug fix with onhold
			ProcessTrackingDetails ptd  = ProcessTrackingDetails.instance(dto.getJobID(), pt, StringUtils.isEmptyOrNull(dto.getDateStarted()) ? null : DateUtils.calendarFromDateStr(dto.getDateStarted()),  StringUtils.isEmptyOrNull(dto.getDateCompleted()) ? null : DateUtils.calendarFromDateStr(dto.getDateCompleted()), dto.getComments(),  user,  experiment, workflow, dto.getStatus(), a, dto.getDaysExpected() , dto.getDetailOrder(), StringUtils.isEmptyOrNull(dto.getDateOnHold())  ? null : DateUtils.calendarFromDateStr(dto.getDateOnHold()),dto.getAlternateName());
			
			
			 // issue 347      
			
				if (dto.getJobID() == null || dto.getJobID().equals("to be assigned"))
					{
				//	ptd  = ProcessTrackingDetails.instance(dto.getJobID(), pt, StringUtils.isEmptyOrNull(dto.getDateStarted()) ? null : DateUtils.calendarFromDateStr(dto.getDateStarted()),  StringUtils.isEmptyOrNull(dto.getDateCompleted()) ? null : DateUtils.calendarFromDateStr(dto.getDateCompleted()), dto.getComments(),  user,  experiment, workflow, dto.getStatus(), a, dto.getDaysExpected() , dto.getDetailOrder(), StringUtils.isEmptyOrNull(dto.getDateOnHold())  ? null : DateUtils.calendarFromDateStr(dto.getDateOnHold()));
					processTrackingDao.createProcessTracking(ptd); 
					}
				else    
					{
					ptd = processTrackingDao.loadById(dto.getJobID());
					ptd.update(dto, user, ptd.getDateStarted());	
					}
   
			return ptd;
			}
		catch (Exception e)
			{
			e.printStackTrace();
			throw new RuntimeException("Error when saving note");
			}
    	}
	
	// issue 210
	public  ProcessTracking saveTask (ProcessTrackingDTO dto)
		{
		ProcessTracking pt  = ProcessTracking.instance(dto.getTaskID(), dto.getTaskDesc());
		if (dto.getTaskID() == null || dto.getTaskID().equals("to be assigned"))
			processTrackingDao.createTask(pt);
		else 
			{
			pt = processTrackingDao.loadByPTbyTaskID(dto.getTaskID());
			pt.update(dto);
			}
		
		return pt;
		}
	
	 public List<String> loadAllWorkFlows()
		{
		return processTrackingDao.loadAllWorkFlows();		
		}
	 
	 // issue 387
	 public List<String> loadAllWorkFlowsNoG1()
		{
		return processTrackingDao.loadAllWorkFlowsNoG1();		
		} 
	 
	 public List<String>loadAllAssignedWorkFlows()
	 	{
		 return processTrackingDao.loadAllAssignedWorkFlows();
	 	}
	 
	 public List<String>loadAllAssignedExperiments()
	 	{
		 return processTrackingDao.loadAllAssignedExperiments();
	 	}
	 
	public ProcessTracking loadByPTbyTaskID(String taskid)
		{
		return processTrackingDao.loadByPTbyTaskID(taskid);
		}
	
	protected String getMailTitle() { return ""; }
	protected String getMailAddress() { return "metabolomics@med.umich.edu"; }
	
	public void deleteTracking (String expID)
		{
		processTrackingDao.deleteTracking(expID);
		}
	
	public void deleteTracking (String expID, String assayID)
		{
		processTrackingDao.deleteTracking(expID, assayID);
		}

	// issue 269
	public List<String> grabUsersWithAssignedTasks ()
		{
		return processTrackingDao.grabUsersWithAssignedTasks();
		}
	
	 public List<Object []> loadTasksAssignedForExpAssay(String expId, String assayId)
	 	{
		 return processTrackingDao.loadTasksAssignedForExpAssay(expId, assayId);
	 	}
	 
	 // issue 269
	 public List<Object []> loadTasksAssignedForUserExpAssay(String email, String expId, String assayId)
		{
		 return processTrackingDao.loadTasksAssignedForUserExpAssay(email, expId, assayId);
		}
	 
	 // issue 269
	 public  List<Object []> listExpAssayForUser(String email)
		{
		 return processTrackingDao.listExpAssayForUser(email);
		}
	 
	 // issue 292
	public String grabMaxCompletedDate (String expId, String assayDescId, int detailOrder)
		{
		return processTrackingDao.grabMaxCompletedDate (expId, assayDescId, detailOrder);	   	 		
		}
	
	 // issue 292
	public String grabMaxOnHoldDate (String expId, String assayDescId, int detailOrder)
		{
		return processTrackingDao.grabMaxOnHoldDate (expId, assayDescId, detailOrder);		 		
		}
	 
	 // issue 287
	 public void doMoveAhead(String wfID, String expID, String assayId, int increment, int trackingorder, String status, String onHoldDate)
		{
		 processTrackingDao.doMoveAhead(wfID, expID, assayId, increment, trackingorder, status, onHoldDate);
		}
	 	 
	 // issue 277
	 public String  grabNumberOfSamplesForEmail (String expID)
		{
		return processTrackingDao.grabNumberOfSamplesForEmail(expID) ;
		}
	 
	 // issue 277
	 public String  grabSampleTypeForEmail (String expID)
	 	{
		return processTrackingDao.grabSampleTypeForEmail(expID);
	 	}
	 
	 public List<Object []> loadAllComments(String exp, String assay)
	 	{
		 return processTrackingDao.loadAllComments(exp, assay);
	 	}
	 public void initializeProcessKids (ProcessTrackingDetails vPTD)
	 	{
		processTrackingDao.initializeProcessKids (vPTD);	 
	 	}
	 
	 // issue 333
	 public List<String> allTrackingPIs()
		{
		List <String>  listPIs = new ArrayList <String> ();
		Map<String, String> map = new HashMap<String, String>();
		
		
		for (ProcessTrackingDetails ptd : listProcTrackDetails())   
		    {
			String name = ptd.getExperiment().getProject().getClient().getLab();
			if (map.get(name) == null)
				{
				map.put(name, "");
				listPIs.add(name);
				}
	    	
			} 
		Collections.sort(listPIs);           
		return listPIs;
		}
	 
	 
	 
	 
	 // issue 
	 public List<String> allTrackingContacts()
		{
		List <String>  listContacts = new ArrayList <String> ();
		Map<String, String> map = new HashMap<String, String>();
		
		
		for (ProcessTrackingDetails ptd : listProcTrackDetails())   
		    {
			
			String name = ptd.getExperiment().getProject().getContactPerson().getFullNameByLast();
			if (map.get(name) == null)
				{
				map.put(name, "");
				listContacts.add(name);
				}
	    	
			} 
		Collections.sort(listContacts);           
		return listContacts;
		}
	 
	 // issue 342
	 
	 public List <ProcessTrackingDetails>  grabNonFinishedProjects(boolean finishedExp, List <ProcessTrackingDetails> glPTD)
	 	{
	 	return grabNonFinishedProjects(finishedExp,  glPTD, true);
	 	}
	 
	 // issue 342
	 public List <ProcessTrackingDetails>  grabNonFinishedProjects(boolean finishedExp, List <ProcessTrackingDetails> glPTD, boolean addBlanks)
	 	{
		 if (!finishedExp)
			{
			List <ProcessTrackingDetails>  tGlPTD = new ArrayList <ProcessTrackingDetails > ();
			List <ProcessTrackingDetails>  tGlPTD2 = new ArrayList <ProcessTrackingDetails > ();
			List <String>  tExpAssays = new ArrayList <String> ();
			tExpAssays = loadFinishedExperiments();		
			for (ProcessTrackingDetails lPtd: glPTD)
				{
			
				if ( lPtd.getJobid().length() >= 7)
					{
					if (!tExpAssays.contains(lPtd.getExperiment().getExpID() + "->" + lPtd.getAssay().getAssayId()))
					    {
						tGlPTD.add(lPtd);
						}
					}
				}
			
			glPTD.clear();
			glPTD.addAll(tGlPTD);
			           
  	// issue 342
			if (addBlanks)
				glPTD = addBlankLinksToPtdList (glPTD, false); 
			//glPTD = processTrackingService.loadAllTasksAssigned(expID, StringParser.parseId(assayDescID), StringUtils.isNullOrEmpty(expID) || expID.equals("All Experiments") , assignedTo, false, inProgress, onHold, completed, inQueue, false, piDD.userNameField.getDefaultModelObjectAsString(), caDD.userNameField.getDefaultModelObjectAsString());
			
			}
		 return glPTD;
	 	}
	 
	 //item 351
	 public List <String>  nullTaskDesc ()
		{
		return  processTrackingDao.nullTaskDesc();
		} 
	     
	public List <String> loadExperimentsGenus (String genusId)
		{
		return processTrackingDao.loadExperimentsGenus(genusId);
		}
	 
	public List <String> loadExperimentSampleType (String sampeleTypeDesc)
		{
		return processTrackingDao.loadExperimentsSampleType(sampeleTypeDesc);
		} 
	
	/// issue 394
	public List <String>  limitedGenusSpecies_tracking(String str)
		{
		
		return processTrackingDao.limitedGenusSpecies_tracking(str);
		}
	
	public List<String> getMatchingTypes_tracking(String str)
		{
		return processTrackingDao.getMatchingTypes_tracking(str);
		}
	 
	 //////////////////////////////////
    }
