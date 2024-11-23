package edu.umich.brcf.shared.layers.dto;

import java.io.Serializable;

import org.apache.wicket.markup.html.form.TextArea;


public class ExperimentNotesDTO implements Serializable
	{
	public static ExperimentNotesDTO instance(String expId, String assayId,
			byte [] imgContents, int batchId, String fileName, String modeStr, String notesStr)
		{
		return new ExperimentNotesDTO(expId, assayId, imgContents, batchId, fileName, modeStr, notesStr);
		}

	/*
	 * public static ExperimentNotesDTO instance(SampleAssay sampleAssay) { return
	 * new ExperimentNotesDTO(sampleAssay.getSample().getSampleID(),
	 * sampleAssay.getAssay().getAssayId(), sampleAssay.getStatus().getId()); }
	 */
	String assayId;
	String expId;
	private byte [] imgContents;
	private byte [] imgContents2;
	private String etext;
	private int batchId;
	private String fileName;
	private String modeStr;
	private String notesStr;
	private TextArea thenote;

	public TextArea getThenote()
		{
	return thenote;
		}

	public void setThenote(TextArea thenote)
		{
	this.thenote = thenote;
		}
	
	
	public String getEtext()
		{
		return etext;
		}
   
	public void setEtext(String etext)   
		{
		this.etext = etext;
		}


	private ExperimentNotesDTO(String expId, String assayId, byte [] imgContents, int batchId, String fileName, String modeStr, String noteStr)
		{
		this.expId = expId;
		this.assayId = assayId;
		this.imgContents = imgContents;
		this.batchId = batchId;
		this.fileName = fileName;
		this.notesStr = notesStr;
		this.modeStr = modeStr;
		
		}
	
	
	

	public ExperimentNotesDTO()
		{
		}


	public void setImgContents(byte[] imgContents)
		{
		this.imgContents = imgContents;
		}

	public byte[] getImgContents()
		{
		return imgContents;
		}
	
	public void setImgContents2(byte[] imgContents2)
		{
		this.imgContents = imgContents2;
		}

	public byte[] getImgContents2()
		{
		return imgContents2;       
		}

	public String getExpId()
		{
		return expId;
		}

	public void setExpId(String expId)
		{
		this.assayId = expId;
		}

	public String getAssayId()
		{
		return assayId;
		}

	public void setAssay(String assayId)
		{
		this.assayId = assayId;
		}
	
	public int getBatchId()
		{
		return batchId;
		}

	public void setBatchId (int batchId)
		{
		this.batchId = batchId;
		}
	
	public String getFileName()
		{
		return fileName;
		}

	public void setFileName(String fileName)
		{
		this.fileName = fileName;
		}
	
	
	public String getNotesStr()
		{
		return notesStr;
		}

	public void setNotesStr(String notesStr)
		{
		this.notesStr = notesStr;
		}
	
	public String getModeStr()
		{
		return modeStr;
		}

	public void setModeStr(String modeStr)
		{
		this.modeStr =modeStr;
		}

	

	}
