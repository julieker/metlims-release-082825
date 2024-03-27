////////////////////////////////////////////////////
//AjaxPIField.java
//Written by Julie Keros, Oct 30 , 2021
// for issue 181
////////////////////////////////////////////////////

package edu.umich.brcf.shared.util.widgets;


import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.apache.wicket.extensions.ajax.markup.html.autocomplete.AutoCompleteTextField;
import org.apache.wicket.model.Model;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.string.Strings;

import edu.umich.brcf.shared.layers.service.ClientService;
import edu.umich.brcf.shared.layers.service.ProcessTrackingService;
import edu.umich.brcf.shared.layers.service.UserService;

//SampleTypeField
public class AjaxPIFieldTracking extends AutoCompleteTextField
	{
	@SpringBean 
	ClientService clientService;
	
	@SpringBean 
	UserService userService;
	
	@SpringBean 
	ProcessTrackingService processTrackingService;
	
	public AjaxPIFieldTracking(String id) 
		{
		super(id, new Model(""));
		}
	
	@Override
	protected Iterator getChoices(String input) 
		{
		if (Strings.isEmpty(input))     
			return Collections.EMPTY_LIST.iterator();
		
		return getUserChoices(input);
		}
	// issue 333
	
	public Iterator getUserChoices(String input)
		{
		List<String> choices = new ArrayList();
		
		try
			{
			// issue 333
			//List<String> contactChoices  = clientService.allTrackingContacts(false);
			List<String> contactChoices  = processTrackingService.allTrackingPIs();
			for (String contact : contactChoices) {
				if (contact.toUpperCase().contains(input.toUpperCase()))
					choices.add(contact);
				}
			}
		catch(IllegalStateException ie){  }
		
		return choices.iterator();
		}
	}
 
