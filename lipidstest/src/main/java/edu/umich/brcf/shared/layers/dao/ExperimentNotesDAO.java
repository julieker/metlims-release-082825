////////////////////////////////////////////////////////////////////
// ExperimentNotesDAO.java
// Written by Jan Wigginton July 2015
////////////////////////////////////////////////////////////////////

package edu.umich.brcf.shared.layers.dao;

import java.util.List;

import javax.persistence.Query;

//import org.springframework.orm.jpa.JpaTemplate;
import org.springframework.util.Assert;

import edu.umich.brcf.shared.layers.domain.Sample;
import edu.umich.brcf.shared.layers.domain.Experiment;
import edu.umich.brcf.shared.layers.domain.ExperimentNotes;



public class ExperimentNotesDAO extends BaseDAO 
	{
	public void createExperimentNotes(ExperimentNotes experimentNotes) 
		{
		
		getEntityManager().persist(experimentNotes);   
		}
	
	/*****************************************
	public void deleteExperimentNotes(ExperimentNotes sampleAssay) 	
		{
		getEntityManager().remove(sampleAssay);
		}
	
	
	public void updateStatusNatively(String sampleId, String assayId, Character status)
		{
		String queryStr = "update Sample_Assays sa set status = ?1 where sample_id = ?2 and assay_id = ?3 " ;
		Query query = getEntityManager().createNativeQuery(queryStr).setParameter(1, status).setParameter(2, sampleId ).setParameter(3, assayId);
		
		int nUpdates = query.executeUpdate();
		}
	
	// JAK fix issues 155 and 159
	public void updateStatusNativelyEfficiently(String status, String assayId, String expId)
	{
	String queryStr = "update Sample_Assays sa set status = ?1 where assay_id = ?2 and sample_id in (select t2.sample_id from sample t2 where exp_id = ?3) " ;

	Query query = getEntityManager().createNativeQuery(queryStr).setParameter(1, status).setParameter(2, assayId).setParameter(3, expId );
	
	  try
	  {
	    int nUpdates = query.executeUpdate();
	    
	  }
	  catch (Exception e)
	  {
		e.printStackTrace();
		
	   }
	
	
	}
	*********************/
	
	
	public ExperimentNotes loadById(String expNotesID)
		{
		ExperimentNotes expNotes = getEntityManager().find(ExperimentNotes.class, expNotesID);
	    //initializeTheKids(expNotes, new String[] { "exp", "assay"	 });
			
		return expNotes;
		}
	
	
	
	/* public ExperimentNotes loadById(ExperimentNotesPK experimentAssayID) 
		{
		Assert.notNull(experimentAssayID);
	
		ExperimentNotes en = getEntityManager().find(ExperimentNotes.class, experimentAssayID);
		//initializeTheKids(sa, new String[] { "status", "assay", "sample" });
		//Hibernate.initialize(sample.getExp().getProject());
		//Hibernate.initialize(sample.getExp().getPriority());
		return en;
		} */
	
	
	public void deleteExperimentNotes(String eid, String aid)
		{
		

		String queryString = "delete experiment_notes where exp_id = ?1 and assay_id = ?2 ";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid);
		
		query.executeUpdate();
		}
	
	public void updateExperimentNotes(String enid, String notes)
		{
	

		String queryString = "update experiment_notes set notes = ?2 where experiment_notes_id = ?1";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, enid).setParameter(2, notes);
	
		query.executeUpdate();
		}

	
	public List <String> maxIdExperimentNotes(String eid, String aid, int batchId)
			{
		
	      
			String queryString = "select max(experiment_notes_id) from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3";
			Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId);
		
			return query.getResultList();
			}
	
	public List <String> maxIdExperimentNotes(String eid, String aid, int batchId, String mode, String notetype )
		{
	

		String queryString = "select max(experiment_notes_id) from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and injection_mode = ?4 and note_type = ?5";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId).setParameter(4,  mode).setParameter(5, notetype);
	
		return query.getResultList();
	}
	
    public List <String> grabFileNames(String eid, String aid, int batchId)
		{
	
	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
		String queryString = "select file_name from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId);
	
		return query.getResultList();
		}     
	
    public List <String> grabFileNames(String eid, String aid, int batchId, String mode, String notetype)
		{
	
	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
		String queryString = "select file_name from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and injection_mode = ?4 and note_type = ?5 and file_name is not null";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId).setParameter(4, mode).setParameter(5, notetype);
	
		return query.getResultList();   
		} 
    
    
    
    public List<Object[]>  grabFileNamesIds(String eid, String aid, int batchId)
		{
	
	  //  System.out.println("here is the eid and aid and batchid:" + eid + " " + aid + " " + batchId);
		String queryString = "select file_name, EXPERIMENT_NOTES_ID from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and file_name is not null";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId);
	
		return query.getResultList();
		} 
   
    public List<Object[]>  grabFileNamesIds(String eid, String aid, int batchId, String mode, String notetype)
		{
	
	   
		String queryString = "select distinct file_name, EXPERIMENT_NOTES_ID from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and injection_mode = ?4 and note_type = ?5 and file_name is not null";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId).setParameter(4, mode).setParameter(5, notetype);

	    List <Object[]> queryToReturn = query.getResultList();
	  
		return query.getResultList();
		} 
    
    
   // leave off here. 
    
    public List<String>  grabNotes(String eid, String aid, int batchId)
  		{
  	
  	   
  		String queryString = "select notes from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and file_name is null";
  		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId);
  	     
  		return query.getResultList();       
  		} 
    
   /* public List<String>  grabNotes(String eid, String aid, int batchId, String mode, String notetype)
  		{
  	
  	   
  		String queryString = "select notes from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and injection_mode = ?4 and note_type = ?5 and file_name is null";
  		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId).setParameter(4, mode).setParameter(5, notetype);
  	      
  		return query.getResultList();       
  		} */
    
    public boolean  filealreadyexists (String eid, String aid, int batchId, String mode, String notetype, String filename)
  
		{
    	String queryString = "select file_name from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and injection_mode = ?4 and note_type = ?5 and file_name =?6 ";
    	Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId).setParameter(4, mode).setParameter(5, notetype).setParameter(6,  filename);
    	if (query.getResultList().size()>1)
    		 return true;
    	return false;
		}
    
    public List<Object[]>  grabNotes(String eid, String aid, int batchId, String mode, String notetype)
		{
	
	  
		String queryString = "select notes, experiment_notes_id from experiment_notes where exp_id = ?1 and assay_id = ?2 and batch_id = ?3 and injection_mode = ?4 and note_type = ?5 and file_name is null order by 2";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, eid).setParameter(2, aid).setParameter(3, batchId).setParameter(4, mode).setParameter(5, notetype);
	  //  System.out.println("HERE IS RESULTS FROM GRABNOTES:" + query.getResultList());        
		return query.getResultList();       
		} 
	
	public void deleteExperimentNote(String enID)       
		{
		
	
		String queryString = "delete experiment_notes where experiment_notes_id = ?1  ";
		Query query = getEntityManager().createNativeQuery(queryString).setParameter(1, enID);      
		
		query.executeUpdate();
		}
	    
	}

	
