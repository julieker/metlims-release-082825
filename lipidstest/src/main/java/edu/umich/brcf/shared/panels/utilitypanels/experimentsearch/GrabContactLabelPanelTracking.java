////////////////////////////////////////////////////
// GrabContactLabelPanel.java

// Written by Julie Keros
// for issue 333 search by contact and PI
////////////////////////////////////////////////////
package edu.umich.brcf.shared.panels.utilitypanels.experimentsearch;

import java.util.Iterator;

import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.form.AjaxFormSubmitBehavior;
import org.apache.wicket.extensions.ajax.markup.html.autocomplete.AutoCompleteTextField;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.spring.injection.annot.SpringBean;

import edu.umich.brcf.shared.layers.service.ClientService;
import edu.umich.brcf.shared.util.widgets.AjaxContactField;
import edu.umich.brcf.shared.util.widgets.AjaxContactFieldTracking;
import edu.umich.brcf.shared.util.widgets.AjaxPIFieldTracking;


public abstract class GrabContactLabelPanelTracking extends Panel
	{
	@SpringBean 
	private ClientService clientService;
	
	private String contact, input; 
	private String searchType = "Name";
	public FeedbackPanel feedbackContact;
	// issue 333     
	public AjaxContactFieldTracking userNameField;
	GrabContactLabelPanelTracking grabContactLabelPanelTracking = this;
	
	
	public GrabContactLabelPanelTracking(String id)
		{
		super(id);
		add(feedbackContact = new FeedbackPanel("feedbackContact"));
		feedbackContact.setOutputMarkupId(true);
		
		add(new GrabContactLabelTrackingForm("grabContactLabelTrackingForm"));
		}
	
	// issue 333
	public Iterator getUserChoices(String input)
		{
		return null;		
		}
	
	public final class GrabContactLabelTrackingForm extends Form 
		{
		public GrabContactLabelTrackingForm(final String id)
			{
			super(id);
			
		//	AjaxClientField userNameField;
			add(userNameField = new AjaxContactFieldTracking("contact")
				{
			// issue 333
				@Override
				public Iterator getUserChoices(String input)
					{
					return grabContactLabelPanelTracking.getUserChoices(input);
					
					} })
				;
			
			
			//add(userNameField = new AjaxContactFieldTracking("contact"));
			userNameField.setOutputMarkupId(true);
			userNameField.add(buildFormSubmitBehavior(false, userNameField));
			}
	
		
		private AjaxFormSubmitBehavior buildFormSubmitBehavior(final boolean isDrop, final AjaxContactFieldTracking nameField)
			{
			return new AjaxFormSubmitBehavior(this, "change") 
				{
				protected void onSubmit(AjaxRequestTarget target) 
					{
					input = isDrop ? contact : ((AutoCompleteTextField)(nameField)).getInput();
					
					Boolean contactExists = false;
					try
						{
						// issue 181
						contactExists = clientService.verifyContactExistsContactSearch(input);
						target.add(feedbackContact);
						GrabContactLabelPanelTracking.this.onSelect(input, target);
						}	
					catch (Exception e) 
						{ 
						GrabContactLabelPanelTracking.this.error(e.getMessage());
						target.add(feedbackContact);
						}
					if (!contactExists)
						{
						System.out.println("moved into the contactcontact not exist" + input);
						GrabContactLabelPanelTracking.this.error("Unable to locate contact with name " + input + " in the database");
						target.add(feedbackContact);      
						}
					}
				};
			}
	
	
		public String getContact() { return contact; }
		public void setContact(String e) { contact = e; }
		}
	
	
	public String getSearchType()
		{
		return searchType;
		}
	
	public void setSearchType(String searchType)
		{
		this.searchType = searchType;
		}
	
	public String getContact() { return contact; }
	public void setContact(String e) { contact = e; }
	
	protected abstract void onSelect(String exp, AjaxRequestTarget target);
	}
	


/*
public abstract class GrabContactLabelPanel extends Panel
	{
	@SpringBean 
	private ClientService clientService;
	
	private String contact, input, searchType = "Id";
	
	private FeedbackPanel feedback;
	
	
	public GrabContactLabelPanel(String id)
		{
		super(id);
		add(feedback = new FeedbackPanel("feedback"));
		feedback.setOutputMarkupId(true);
		
		add(new GrabContactLabelForm("grabContactLabelForm"));
		}
		
	
	public final class GrabContactLabelForm extends Form 
		{
		public GrabContactLabelForm(final String id)
			{
			super(id);
			
			AjaxClientField contactNameField;
			add(contactNameField = new AjaxClientField("contact")
				{
				@Override
				public boolean isVisible()  { return "Name".equals(getSearchType()); }
				});
			contactNameField.setOutputMarkupId(true);
			contactNameField.add(buildFormSubmitBehavior(false, contactNameField));
			
			DropDownChoice<String> contactIdDrop;
			add(contactIdDrop = (DropDownChoice<String>) buildDropdown("contactIdDrop").setOutputMarkupId(true));
			contactIdDrop.add(buildFormSubmitBehavior(true, contactNameField));
			}
	
		
		private DropDownChoice buildDropdown(String id)
			{
			LoadableDetachableModel <List<String>> contactListModel = new LoadableDetachableModel<List<String>>() 
				{
				@Override
				protected List<String> load() { return clientService.allContactsWithIds(); }
				};
			
			return new DropDownChoice<String>(id, new PropertyModel<String>(this, "contact"), contactListModel)
				{
				@Override
				public boolean isVisible()  { return "Id".equals(getSearchType()); }
				};
			}
		
		
		private AjaxFormSubmitBehavior buildFormSubmitBehavior(final boolean isDrop, final AjaxClientField nameField)
			{
			return new AjaxFormSubmitBehavior(this, "change") 
				{
				protected void onSubmit(AjaxRequestTarget target) 
					{
					System.out.println("Running the inner submit behavior");
					input = isDrop ? contact : ((AutoCompleteTextField)(nameField)).getInput();
					
					Boolean contactExists = false;
					try
						{
						contactExists = clientService.verifyContactExists(input);
						target.add(feedback);
						GrabContactLabelPanel.this.onSelect(input, target);
						}	
					catch (Exception e) 
						{ 
						GrabContactLabelPanel.this.error(e.getMessage());
						target.add(feedback);
						}
					
					if (!contactExists)
						{
						GrabContactLabelPanel.this.error("Unable to locate contact with name " + input + " in the database");
						target.add(feedback);
						}
					}
				};
			}
	
	
		public String getSearchType() { return searchType; }
		public void setSearchType(String st) { searchType = st; }
		
		public String getContact() { return contact; }
		public void setContact(String e) { contact = e; }
		}
	
	
	public String getContact() { return contact; }
	public void setContact(String e) { contact = e; }
	
	
	public String getSearchType()  { return searchType; }
	public void setSearchType(String searchType) { this.searchType = searchType; }

	
	protected abstract void onSelect(String exp, AjaxRequestTarget target);
	} */
	
	
