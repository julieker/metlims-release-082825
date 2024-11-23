/******************
 * Created by Julie Keros
 * Date: Nov 11 2020 
 * To store experiments associated with assays
 * 
 * 
 */
// issue 100
package edu.umich.brcf.shared.layers.domain;
/************************************
 * Created by Julie Keros issue 100 to associate experiments with assays
 */

import java.io.Serializable;
import java.util.Calendar;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import edu.umich.brcf.shared.layers.dto.ProcessTrackingDetailsDTO;
import edu.umich.brcf.shared.util.utilpackages.CalendarUtils;
import edu.umich.brcf.shared.util.utilpackages.StringUtils;

@Entity()
@org.hibernate.annotations.Entity(mutable = false)
@Table(name = "experiment_notes")
public class ExperimentNotes implements Serializable
	{
	
	/*public static ExperimentNotes instance(Experiment experiment, Assay assay, byte [] imgContents)
		{
		return new ExperimentNotes(experiment, assay, imgContents);
		}*/
	
	 public static ExperimentNotes instance(Experiment experiment, Assay assay, byte [] imgContents, int batchId, String fileName, String modeStr, String notesStr)
		{
	
		return new ExperimentNotes(null, experiment, assay, imgContents, batchId, fileName, modeStr, notesStr,null);
		} 
	 
	 public static ExperimentNotes instance(Experiment experiment, Assay assay, byte [] imgContents, int batchId, String fileName, String modeStr, String notesStr, String notes)
		{
	
		return new ExperimentNotes(null, experiment, assay, imgContents, batchId, fileName, modeStr, notesStr, notes);
		} 
	
	 
		@Id()
		@GeneratedValue(generator = "IdGeneratorDAO")
		@GenericGenerator(name = "IdGeneratorDAO", strategy = "edu.umich.brcf.shared.layers.dao.IdGeneratorDAO", parameters = {
				@Parameter(name = "idClass", value = "ExperimentNotes"), @Parameter(name = "width", value = "10") })
		@Column(name = "EXPERIMENT_NOTES_ID", unique = true, nullable = false, length = 10, columnDefinition = "CHAR(10)")
		private String expNotesID;
	 
	 
	 
	 
	// Issue 79
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EXP_ID", referencedColumnName = "EXP_ID", nullable = false)
	@org.hibernate.annotations.ForeignKey(name = "EXPERIMENT_NOTES_FK1")
	private Experiment exp;
	
	
	
	@Lob()
	@Column(name = "CONTENTS", nullable = false, columnDefinition = "BLOB(4000)")
	protected byte[] imgContents;
	
	
	@Basic()
	@Column(name = "BATCH_ID", nullable = true,  columnDefinition = "number" )
	private int batchId ;
	
	@Basic()
	@Column(name = "FILE_NAME", nullable = false, columnDefinition = "VARCHAR2(150)")
	protected String fileName;    
	
	
	@Basic()
	@Column(name = "INJECTION_MODE", nullable = false, columnDefinition = "VARCHAR2(50)")
	protected String injectionMode;    
	
	@Basic()
	@Column(name = "NOTE_TYPE", nullable = false, columnDefinition = "VARCHAR2(100)")
	protected String noteType;  
	
	@Basic()
	@Column(name = "NOTES", nullable = false, columnDefinition = "VARCHAR2(4000)")
	protected String notes;  
	
	
	

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ASSAY_ID", referencedColumnName = "ASSAY_ID", nullable = false )
	@org.hibernate.annotations.ForeignKey(name = "EXPERIMENT_NOTES_FK2")
	private Assay assay;
	public ExperimentNotes()       
		{
		}
	

	
	
	
	private ExperimentNotes(String expNotesID, Experiment experiment, Assay assay, byte [] imgContents, int batchId, String fileName, String modeStr , String noteType, String notes)
		{
		this.assay = assay;
		this.exp = experiment;
		this.expNotesID = expNotesID;	
		this.imgContents = imgContents;
		this.batchId = batchId;
		this.fileName = fileName;
		this.injectionMode = modeStr;
		this.noteType = noteType;
		this.notes = notes;
		   
		
		}
	
	public void update(Experiment experiment , Assay assay, byte [] imgContents, int batchId, String fileName, String modeStr , String noteType, String notes)
		{		
		this.assay = assay;
		this.exp = experiment;
		this.imgContents = imgContents;
		this.batchId = batchId;
		this.fileName = fileName;
		this.injectionMode = modeStr;
		this.noteType = noteType;
		this.notes = notes;
		System.out.println("HERE ARE NOTES:" + notes);
		} 
	
	
	
	
	public String getExpNotesID()
		{
		return expNotesID;
		}
	
	public Experiment getExperiment()
		{
		return exp;
		}
	public Assay getAssay()
		{
		return assay;
		}   
	
	public byte [] getimgContents()
		{
		return imgContents;
		}  
	 public int getBatchId()
		{
		return batchId;
		}  
	 public String getFileName()
		{
		return fileName;
		} 
	 public String getInjectionMode()
		{
		return injectionMode;
		}
	 public String getNoteType()
		{
		return noteType;
		}
	 public String getNotes()
		{
		return notes;
		}
	
	}
