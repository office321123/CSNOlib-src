/*******************************************************************************
 * Copyright 2014 Centre for Development of Advanced Computing(C-DAC), Pune
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/
package in.cdac.medinfo.csnotk.csnolib.test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import in.cdac.medinfo.csnotk.csnolib.commons.EnumAcceptability;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumState;
import in.cdac.medinfo.csnotk.csnolib.service.ImportService;
import in.cdac.medinfo.csnotk.csnolib.service.SearchService;

//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;
/**
 * SampleforSuggestAPI class contains the sample code for implementing the
 * suggest APIs in SNOMEDAgent class in CSNOLib. SNOMEDAgent contains the
 * suggest APIs. getSuggestions method is overloaded.
 */
public class SNOMEDAgentSuggestAPI {
	/**
	 * Main method
	 *
	 * @param args
	 */
	public static void main(String[] args) {
		
		ImportService importService= new ImportService();
		SearchService searchService = new SearchService();
//		importService.init();
		importService.init("F:\\Snomed Ct Testing\\Data","F:\\CSNOtk Search Test\\log",100,50,50);
		Logger logger = LogManager.getLogger(TestSimpleMap.class);
		logger.info(LoggerUtility.CONSOLE, "Do you want to create database (y/n)");
		BufferedReader serviceInput = new BufferedReader(
				new InputStreamReader(System.in));
		try {
			String dbOverride = serviceInput.readLine();
			if(dbOverride.equalsIgnoreCase("y"))
			{
				logger.info(LoggerUtility.CONSOLE, "Please Enter SNOMED CT Release file path till Snapshot");
				String snomedDirPath=serviceInput.readLine();
				boolean check=importService.createSNOMEDdb(snomedDirPath, true);
				if(check){
					logger.info(LoggerUtility.CONSOLE, "Do you want to create SNOMED CT Refset database (y/n)");
					String refsetDbOverride = serviceInput.readLine();
					if(refsetDbOverride.equalsIgnoreCase("y"))
					{
						importService.createSNOMEDRefsetdb(snomedDirPath, true);
					}
				}
			}
		} catch (IOException e1) {
			//Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e1));
		}

logger.info(LoggerUtility.CONSOLE, "Do you want to create SNOMED CT Extension database (y/n)");

		try {
			String dbOverride = serviceInput.readLine();
			if(dbOverride.equalsIgnoreCase("y"))
			{
				logger.info(LoggerUtility.CONSOLE, "Please Enter SNOMED CT Extension Release directory path till Snapshot");
				String snomedExtDirPath=serviceInput.readLine();
				importService.createExtensiondb(snomedExtDirPath, true);
			}
		} catch (IOException e1) {
			//Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e1));
		}

		logger.info(LoggerUtility.CONSOLE, "Sample for Suggest API. Please select the "
						+ "service you want to use\n1.Suggest by Term\n2.Suggest by Limit\n"
						+ "3.Suggest by State\n4.Suggest by Hierarchy\n5."
						+ "Suggest by Acceptability\n"
						+ "Please enter any of the above options:");
		try {

			// converts the user input to integer value
			int param = Integer.parseInt(serviceInput.readLine());
			logger.info(LoggerUtility.CONSOLE, "Parameter: term\n"
					+ "It refers to the term that is to be searched"
					+ " in the SNOMED CT Repository. Examples- fever,"
					+ "myocardial infarction,etc. \nPlease enter Search term:");
			/**
			 * termInput takes user Input for the search term.
			 */
			BufferedReader termInput = new BufferedReader(
					new InputStreamReader(System.in));
			/**
			 * matchTerm contains the actual search term. It can be a SNOMED CT
			 * clinical term defined in SNOMED CT.
			 */
			String matchTerm = termInput.readLine();


			switch (param) {
			case 1: {
				Set<String> descriptions = searchService.getSuggestions(matchTerm,null,null,false);

				// Prints the size of the list of suggestions obtained.
				logger.info(LoggerUtility.CONSOLE, "SIZE OF DESC : {}" , descriptions.size());

				// Prints the list of suggestions obtained
				for (String description : descriptions) {
					logger.info(LoggerUtility.CONSOLE, description);
				}
				break;
			}

			case 2: {
				logger.info(LoggerUtility.CONSOLE, "Parameter: returnlimit\n"
						+ "It refers to the maximum number of matching"
						+ " terms to be returned. It should be a numeric "
						+ "value. Pass -1 to get all the results."
						+ " \nPlease enter return limit:");
				/**
				 * returnlimitInput takes user Input for the return limit.
				 */
				BufferedReader returnlimitInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * To specify the maximum number of matching terms to be
				 * returned. To get all the suggestions, returnlimit should
				 * be -1.
				 */
				int returnlimit = Integer.parseInt(returnlimitInput.readLine()
						.trim());
				// ------------------suggest(term, returnlimit);
				Set<String> descriptions = searchService.getSuggestions(matchTerm,
						returnlimit,null,null,false);

				// Prints the size of the list of suggestions obtained.
				logger.info(LoggerUtility.CONSOLE, "SIZE OF DESC : {}" , descriptions.size());

				// Prints the list of suggestions obtained
				for (String description : descriptions) {
					logger.info(LoggerUtility.CONSOLE, description);
				}
				break;
			}
			case 3: {
				logger.info(LoggerUtility.CONSOLE, "Parameter: returnlimit\n"
						+ "It refers to the maximum number of matching"
						+ " terms to be returned. It should be a numeric "
						+ "value. Pass -1 to get all the results."
						+ " \nPlease enter return limit:");
				/**
				 * returnlimitInput takes user Input for the return limit.
				 */
				BufferedReader returnlimitInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * To specify the maximum number of matching terms to be
				 * returned. To get all the suggestions, returnlimit should
				 * be -1.
				 */
				int returnlimit = Integer.parseInt(returnlimitInput.readLine()
						.trim());
				logger.info(LoggerUtility.CONSOLE, "Parameter: state\n"
								+ "It refers to the state of the component to be "
								+ "returned. Possible values are- active,inactive,both."
								+ " \nPlease enter state:");

				/**
				 * stateInput takes user Input for the state of the Concept.
				 */
				BufferedReader stateInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * enumState defines the active status of the SNOMED CT
				 * Component. The possible values for this attribute are defined
				 * in the enum EnumState [ active,inactive,both]. If enumState
				 * is active, only active components shall be returned by the
				 * API. If enumState is inactive, only inactive components shall
				 * be returned. If enumState is both, both active and inactive
				 * components shall be returned.
				 */
				EnumState enumState = EnumState.getEnum(stateInput.readLine()
						);
				// ------------------suggest(term ,state,returnlimit);
				Set<String> descriptions = searchService.getSuggestions(matchTerm,
						enumState, returnlimit,null,null,false);

				// Prints the size of the list of suggestions obtained.
				logger.info(LoggerUtility.CONSOLE, "SIZE OF DESC : {}" , descriptions.size());

				// Prints the list of suggestions obtained
				for (String description : descriptions) {
					logger.info(LoggerUtility.CONSOLE, description);
				}
				break;
			}
			case 4: {
				logger.info(LoggerUtility.CONSOLE, "Parameter: returnlimit\n"
						+ "It refers to the maximum number of matching"
						+ " terms to be returned. It should be a numeric "
						+ "value. Pass -1 to get all the results."
						+ " \nPlease enter return limit:");
				/**
				 * returnlimitInput takes user Input for the return limit.
				 */
				BufferedReader returnlimitInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * To specify the maximum number of matching terms to be
				 * returned. To get all the suggestions, returnlimit should
				 * be -1.
				 */
				int returnlimit = Integer.parseInt(returnlimitInput.readLine()
						.trim());
				logger.info(LoggerUtility.CONSOLE, "Parameter: state\n"
								+ "It refers to the state of the component to be "
								+ "returned. Possible values are- active, inactive, both."
								+ " \nPlease enter state:");
				/**
				 * stateInput takes user Input for the state of the Concept.
				 */
				BufferedReader stateInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * enumState defines the active status of the SNOMED CT
				 * Component. The possible values for this attribute are defined
				 * in the enum EnumState [ active,inactive,both]. If enumState
				 * is active, only active components shall be returned by the
				 * API. If enumState is inactive, only inactive components shall
				 * be returned. If enumState is both, both active and inactive
				 * components shall be returned.
				 */
				EnumState enumState = EnumState.getEnum(stateInput.readLine()
						);
				logger.info(LoggerUtility.CONSOLE, "Parameter: semantictag\n"
								+ "It refers to the semantic tag in which the results are"
								+ "to be searched for. Possible values are as follows-\n"
								+ "all - It will search for SNOMED CT terms in all semantic tags\n"
								+ "Other possible values are- procedure, disorder, finding,"
								+ " observable entity, body structure, organism, substance, "
								+ "specimen, special concept, linkage concept, physical force,"
								+ " event, environment, geographic location, social concept, "
								+ "situation, staging scale, physical object, qualifier value,"
								+ " record artifact, person, link assertion, namespace concept,"
								+ " attribute, assessment scale, racial group, tumor staging, "
								+ "occupation, morphologic abnormality, cell, cell structure, "
								+ "ethnic group, product, inactive concept, navigational concept,"
								+ " life style, regime/therapy, religion/philosophy ."
								+ " \nPlease enter semantic tag:");

				/**
				 * semTagInput takes user Input for the semantic tag in which
				 * the term has to be searched for.
				 */
				BufferedReader semTagInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * enumSemantictag specifies the semantic tag in which the term
				 * has to be searched. The possible values for this attribute
				 * are defined in the enum EnumSemanticTag [ all, procedure,
				 * disorder, finding, observable entity, body structure,
				 * organism, substance, specimen, special concept, linkage
				 * concept, physical force, event, environment, geographic
				 * location, social concept, situation, staging scale, physical
				 * object, qualifier value , record artifact, person, link
				 * assertion, namespace concept, attribute, assessment scale,
				 * racial group, tumor staging, occupation, morphologic
				 * abnormality, cell, cell structure, ethnic group, product,
				 * inactive concept, navigational concept, life style,
				 * regime/therapy, religion/philosophy ]
				 */
				List<String> semanticTagList = new ArrayList<String>();
				semanticTagList.addAll(Arrays.asList(semTagInput.readLine().split("[++]")));

				// ------------------suggest(term
				// ,state,semantictag,returnlimit);
				Set<String> descriptions = searchService.getSuggestions(matchTerm,
						enumState,semanticTagList, returnlimit,null,null,false);

				// Prints the size of the list of suggestions obtained.
				logger.info(LoggerUtility.CONSOLE, "SIZE OF DESC : {}" , descriptions.size());

				// Prints the list of suggestions obtained
				for (String description : descriptions) {
					logger.info(LoggerUtility.CONSOLE, description);
				}
				break;
			}
			case 5: {
				logger.info(LoggerUtility.CONSOLE, "Parameter: returnlimit\n"
						+ "It refers to the maximum number of matching"
						+ " terms to be returned. It should be a numeric "
						+ "value. Pass -1 to get all the results."
						+ " \nPlease enter return limit:");
				/**
				 * returnlimitInput takes user Input for the return limit.
				 */
				BufferedReader returnlimitInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * To specify the maximum number of matching terms to be
				 * returned. To get all the suggestions, returnlimit should
				 * be -1.
				 */
				int returnlimit = Integer.parseInt(returnlimitInput.readLine()
						.trim());
				logger.info(LoggerUtility.CONSOLE, "Parameter: state\n"
								+ "It refers to the state of the component to be "
								+ "returned. Possible values are- active, inactive, both."
								+ " \nPlease enter state:");
				/**
				 * stateInput takes user Input for the state of the Concept.
				 */
				BufferedReader stateInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * enumState defines the active status of the SNOMED CT
				 * Component. The possible values for this attribute are defined
				 * in the enum EnumState [ active,inactive,both]. If enumState
				 * is active, only active components shall be returned by the
				 * API. If enumState is inactive, only inactive components shall
				 * be returned. If enumState is both, both active and inactive
				 * components shall be returned.
				 */
				EnumState enumState = EnumState.getEnum(stateInput.readLine()
						);
				logger.info(LoggerUtility.CONSOLE, "Parameter: semantictag\n"
								+ "It refers to the semantic tag in which the results are"
								+ "to be searched for. Possible values are as follows-\n"
								+ "all - It will search for SNOMED CT terms in all semantic tags\n"
								+ "Other possible values are- procedure, disorder, finding,"
								+ " observable entity, body structure, organism, substance, "
								+ "specimen, special concept, linkage concept, physical force,"
								+ " event, environment, geographic location, social concept, "
								+ "situation, staging scale, physical object, qualifier value,"
								+ " record artifact, person, link assertion, namespace concept,"
								+ " attribute, assessment scale, racial group, tumor staging, "
								+ "occupation, morphologic abnormality, cell, cell structure, "
								+ "ethnic group, product, inactive concept, navigational concept,"
								+ " life style, regime/therapy, religion/philosophy ."
								+ " \nPlease enter semantic tag:");
				/**
				 * semTagInput takes user Input for the semantic tag in which
				 * the term has to be searched for.
				 */
				BufferedReader semTagInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * enumSemantictag specifies the semantic tag in which the term
				 * has to be searched. The possible values for this attribute
				 * are defined in the enum EnumSemanticTag [ all,procedure,
				 * disorder, finding, etc]
				 */
				List<String> semanticTagList = new ArrayList<String>();
				semanticTagList.addAll(Arrays.asList(semTagInput.readLine().split("[++]")));


				logger.info(LoggerUtility.CONSOLE, "Parameter: acceptability\n"
								+ "refers to the acceptability value for the search term."
								+ "Possible values are as follows-\n"
								+ "[preferred, preferredexcludingfsn, synonyms, acceptable, all]"
								+ " \nPlease enter acceptability:");
				/**
				 * acceptabilityInput takes user Input for acceptability
				 */
				BufferedReader acceptabilityInput = new BufferedReader(
						new InputStreamReader(System.in));
				/**
				 * enumAcceptability refers to the acceptability value for the
				 * search term. Its possible values have been defined in the
				 * enum EnumAcceptability [preferred, preferredexcludingfsn,
				 * synonyms, acceptable, all]. If enumAcceptability is
				 * preferred, only preferred terms shall be returned by the API.
				 * If enumAcceptability is preferredexcludingfsn, only preferred
				 * terms excluding FSN shall be returned. If enumAcceptability
				 * is synonyms, only synonyms shall be returned. If
				 * enumAcceptability is acceptable, only acceptable terms shall
				 * be returned. If enumAcceptability is all, all terms shall be
				 * returned, irrespective of their acceptability value.
				 */
				EnumAcceptability enumAcceptability = EnumAcceptability
						.getEnum(acceptabilityInput.readLine());
				Set<String> descriptions = searchService.getSuggestions(matchTerm,
						enumState, semanticTagList, enumAcceptability,
						returnlimit,null,null,false);

				// Prints the size of the list of suggestions obtained.
				logger.info(LoggerUtility.CONSOLE, "SIZE OF DESC : {}" , descriptions.size());

				// Prints the list of suggestions obtained
				for (String description : descriptions) {
					logger.info(LoggerUtility.CONSOLE, description);
				}
				break;
			}
			default: {
				logger.info(LoggerUtility.CONSOLE, "Invalid option");
			}
			}
		} catch (NumberFormatException e) {
			// TODO Auto-generated catch block
			logger.error(LoggerUtility.CONSOLE, LoggerUtility.createErrorMessage(e));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			logger.error(LoggerUtility.CONSOLE, LoggerUtility.createErrorMessage(e));
		}

	}
}
