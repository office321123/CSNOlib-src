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
package in.cdac.medinfo.csnotk.csnolib.service;

import java.io.Serializable;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import in.cdac.medinfo.csnotk.csnolib.luceneindexutils.SearchIndex;
import in.cdac.medinfo.csnotk.csnolib.commons.Constants;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumAcceptability;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumLangRefset;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumSemanticTag;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumState;
import in.cdac.medinfo.csnotk.csnolib.model.CompositeDescription;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.Description;
import in.cdac.medinfo.csnotk.csnolib.model.SimpleMapRefsetResult;
import in.cdac.medinfo.csnotk.csnolib.model.Identifier;
import in.cdac.medinfo.csnotk.csnolib.util.KeyBasedComparator;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;


/**
 * Provides the basic methods to query the SNOMED CT repository for finding
 * suggestions and searching {@link Concept}s.
 */
public class SearchService implements Serializable{
	private static final long serialVersionUID = 1L;
	private static final String RANGE= "[0-9]*";
	private static final String SNOMED_RT = "snomed rt";
	private static final String ENUM_STATE = "enumState :";
	private static final String ENUM_ACCEPTABILITY = "enumAcceptability :";
	private static final String ENUM_SEMANTIC_TAG = "enumSemanticTag :";
	private static final String INVALID_PARAMETER = "INVALID PARAMETER";
	private SearchIndex searchAgent = new SearchIndex();
	private static List<List<String>> langRefset= new ArrayList<>();

	/**
	 * Searches given conceptId in the SNOMED CT repository<br>
	 * @param conceptId String it will search on the basis of given conceptId and also use for checking
	 * the entered conceptId is valid or not<br>
	 * @return Object of {@link Concept} respected to given conceptId
	 *
	 */

	public Concept search(final String conceptId){
		Logger logger = LogManager.getLogger(SearchService.class);
		if(conceptId!=null){
			try{
				return searchAgent.search(conceptId);
			}catch (ParseException | IOException e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}catch (Exception e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
		}
		return null;

	}

	/**
	 * Searches given term/text or concept id in SNOMED CT repository. Result includes active as well as inactive terms.
	 * @param matchTerm {@link String} term/text or Concept ID to be searched.
	 * @param groupByConcept boolean value, if true, then method will return set of {@link CompositeDescription} which will contain one
	 *  			description from one concept.
	 * @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link CompositeDescription} matching the given term/text or Concept ID.
	 */

	public Set<CompositeDescription> search(String matchTerm, boolean groupByConcept,String refsetId, List<String> parentIdList,boolean excludeConcept) {
		PropertyReader.loadSystemProperties();
		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));

		Set<CompositeDescription> searchedDescriptions = searchAgent.search(queryParams,true);
		if(searchedDescriptions.isEmpty()){
			queryParams.put(Constants.MAX_RECORDS,Arrays.asList("0"));
			searchedDescriptions = searchAgent.search(queryParams,true);
		}



		if(parentIdList!=null && !parentIdList.isEmpty() )
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		if(groupByConcept)
		{
			return processForGroupByConcept(searchedDescriptions);
		}
		return searchedDescriptions;
	}

	/**
	 * Searches limited best matching terms for given term/text or concept iD in SNOMED CT repository.
	 * @param matchTerm {@link String} term/text or Concept ID to be searched in SNOMED CT repository.
	 * @param returnLimit Maximum number of matching terms to be fetched.	 *
	 * @param groupByConcept boolean value, if true, then method will return set of {@link CompositeDescription} which will contain one
	 *  			description from one concept.
	 *@param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 *@param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link CompositeDescription} matching the given term/text or Concept ID.
	 */

	public Set<CompositeDescription> search(String matchTerm, int returnLimit, boolean groupByConcept,String refsetId, List<String> parentIdList,boolean excludeConcept
			) {

		Set<CompositeDescription> output = new LinkedHashSet<>();

		int returnlimit = -1;

		PropertyReader.loadSystemProperties();
		returnlimit = Integer.parseInt(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT));

		Set<CompositeDescription> searchedDescriptions = search(matchTerm, groupByConcept,refsetId,parentIdList,false);
		if (-1 >= returnLimit || returnlimit <= returnLimit) {
			return searchedDescriptions;
		}
		if (null != searchedDescriptions) {
			for (CompositeDescription description : searchedDescriptions) {
				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description);
			}
		}

		if(parentIdList!=null && !parentIdList.isEmpty() && searchedDescriptions != null)
		{
			searchedDescriptions = processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		if(groupByConcept)
		{
			return processForGroupByConcept(searchedDescriptions);
		}
		return output;
	}



	/**
	 * Searches given term/text or concept id in the SNOMED CT repository based on provided component state (active, inactive, both).
	 * by the user.
	 * @param matchTerm {@link String} term/text or Concept ID to be searched in SNOMED CT repository.
	 * @param enumState {@link EnumState} State of a component.<br>
	 *            If enumState is,<br>
	 *  		  active - It will return only active Components.<br>
	 * 			  inactive - It will return only inactive Components.<br>
	 * 			  both - It will return both active and inactive Components.<br>
	 * @param returnLimit Maximum number of matching terms to be fetched.
	 * @param groupByConcept boolean value, if true, then method will return set of {@link CompositeDescription} which will contain one
	 *  			description from one concept.
	 *  @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 *  @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link CompositeDescription} matching the given term/text or Concept ID.
	 */

	public Set<CompositeDescription> search(String matchTerm, EnumState enumState,
			int returnLimit, boolean groupByConcept,String refsetId, List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);

		Set<CompositeDescription> output = new LinkedHashSet<>();
		if (enumState == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}

		if (EnumState.BOTH == enumState) {
			return search(matchTerm, returnLimit, groupByConcept,refsetId,parentIdList,excludeConcept);
		}

		int returnlimit = -1;

		PropertyReader.loadSystemProperties();
		returnlimit = Integer.parseInt(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT));

		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));


		Set<CompositeDescription> searchedDescriptions = searchAgent.search(queryParams,true);

		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		if(groupByConcept)
		{
			searchedDescriptions = processForGroupByConcept(searchedDescriptions);
		}

		if (-1 >= returnLimit || returnlimit <= returnLimit) {
			return searchedDescriptions;
		}

		if (null != searchedDescriptions) {
			for (CompositeDescription description : searchedDescriptions) {

				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description);

			}
		}

		return output;
	}

	/**
	 * Searches given term/text or concept id in the SNOMED CT repository based on provided component state, semantic tag.
	 * @param matchTerm {@link String} term/text or Concept ID to be searched in SNOMED CT repository.
	 * @param enumState {@link EnumState} State of a component.<br>
	 *            If enumState is,<br>
	 *  		  active - It will return only active Components.<br>
	 * 			  inactive - It will return only inactive Components.<br>
	 * 			  both - It will return both active and inactive Components.<br>
	 * @param enumSemanticTagList
	 *            {@link List EnumSemanticTag} Refers to the List of Semantic Tags in which SNOMED CT term/text or concept id will be searched. <br>
	 *            If enumSemanticTag is,<br>
	 *            all - It will search SNOMED CT term in all the Semantic Tags.<br>
	 *            For other possible values please refer {@link EnumSemanticTag}.<br>
	 *            A list of {@link EnumSemanticTag} can also be provide in which search/suggest is to be perform.<br>
	 * @param returnLimit Maximum number of matching terms to be fetched.
	 * @param groupByConcept boolean value, if true, then method will return set of {@link CompositeDescription} which will contain one
	 *  			description from one concept.
	 *  @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 *  @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link CompositeDescription} matching the given term/text or Concept ID.
	 */

	public Set<CompositeDescription> search(String matchTerm, EnumState enumState,
			List<String> semanticTagList, int returnLimit, boolean groupByConcept,String refsetId, List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);

		Set<CompositeDescription> output = new LinkedHashSet<>();
		if (enumState == null){
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (semanticTagList == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_SEMANTIC_TAG + semanticTagList;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}

		if (semanticTagList.contains("all")||semanticTagList.contains("ALL")) {
			return search(matchTerm, enumState, returnLimit, groupByConcept,refsetId,parentIdList,excludeConcept);
		}

		int returnlimit = -1;

		PropertyReader.loadSystemProperties();
		returnlimit = Integer.parseInt(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT));

		semanticTagList=this.validateSemanticTag(semanticTagList);
		if(semanticTagList==null)
			return output;

		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		queryParams.put(Constants.SEMANTIC_TAG,semanticTagList);
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));

		Set<CompositeDescription> searchedDescriptions = searchAgent.search(queryParams,true);
		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		if(groupByConcept)
		{
			searchedDescriptions = processForGroupByConcept(searchedDescriptions);
		}

		if (-1 >= returnLimit || returnlimit <= returnLimit) {
			return searchedDescriptions;
		}

		if (null != searchedDescriptions) {
			for (CompositeDescription description : searchedDescriptions) {

				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description);

			}
		}

		return output;
	}


	public Set<CompositeDescription> search(String matchTerm, EnumState enumState,
		List<String> semanticTagList, int returnLimit, boolean groupByConcept,String refsetId, List<String> parentIdList,boolean fullConcept,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);

		Set<CompositeDescription> output = new LinkedHashSet<>();
		if (enumState == null){
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (semanticTagList == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_SEMANTIC_TAG + semanticTagList;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}

		if (semanticTagList.contains("all")||semanticTagList.contains("ALL")) {
			return search(matchTerm, enumState, returnLimit, groupByConcept,refsetId,parentIdList,excludeConcept);
		}

		int returnlimit = -1;

		PropertyReader.loadSystemProperties();
		returnlimit = Integer.parseInt(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT));

		semanticTagList=this.validateSemanticTag(semanticTagList);
		if(semanticTagList==null)
			return output;

		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		queryParams.put(Constants.SEMANTIC_TAG,semanticTagList);
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));

		Set<CompositeDescription> searchedDescriptions = searchAgent.search(queryParams,fullConcept);
		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		if(groupByConcept)
		{
			searchedDescriptions = processForGroupByConcept(searchedDescriptions);
		}

		if (-1 >= returnLimit || returnlimit <= returnLimit) {
			return searchedDescriptions;
		}

		if (null != searchedDescriptions) {
			for (CompositeDescription description : searchedDescriptions) {

				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description);

			}
		}

		return output;
	}

	/**
	 * Searches given term/text or concept id in the SNOMED CT repository based on provided component state, semantic tag, acceptability.
	 * @param matchTerm {@link String} term/text or Concept ID to be searched in SNOMED CT repository.
	 * @param enumState {@link EnumState} State of a component.<br>
	 *            If enumState is,<br>
	 *  		  active - It will return only active Components.<br>
	 * 			  inactive - It will return only inactive Components.<br>
	 * 			  both - It will return both active and inactive Components.<br>
	 * @param enumSemanticTagList
	 *            {@link EnumSemanticTag} Refers to the Semantic Tag in which SNOMED CT term/text or concept id will be searched. <br>
	 *            If enumSemanticTag is,<br>
	 *            all - It will search SNOMED CT term in all the Semantic Tags.<br>
	 *            For other possible values please refer {@link EnumSemanticTag}.<br>
	 *            A list of {@link EnumSemanticTag} can also be provide in which search/suggest is to be perform.<br>
	 * @param enumAcceptability
	 *            {@link EnumAcceptability} Represents the type of description i.e. whether the search results contains preferred terms or
	 *            preferred terms other than FSN, only acceptable terms or synonyms.<br>
	 *            If enumAcceptability is, <br>
	 *            preferred - refers to all preferred description for a concept (including FSN). <br>
	 *  		  preferredexcludingfsn - refers to SNOMEDCT description for preferred terms excluding FSN.<br>
	 *  		  synonyms - refers to all description for a concept (excluding FSN).<br>
	 * 		  	  acceptable- refers to all description for a concept excluding preferred.<br>
	 *  		  all - refers to all description for a concept (both preferred and acceptable).<br>
	 * @param returnLimit Maximum number of matching terms to be fetched.
	 * @param groupByConcept boolean value, if true, then method will return set of {@link CompositeDescription} which will contain one
	 *  			description from one concept.
	 *  @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 *  @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link CompositeDescription} matching the given term/text or Concept ID.
	 */

	public Set<CompositeDescription> search(String matchTerm, EnumState enumState,
			List<String> semanticTagList, EnumAcceptability enumAcceptability, int returnLimit, boolean groupByConcept, String refsetId, List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);
		Set<CompositeDescription> output = new LinkedHashSet<>();
		if (enumState == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (semanticTagList == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_SEMANTIC_TAG + semanticTagList;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (enumAcceptability == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_ACCEPTABILITY
					+ enumAcceptability;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}

		if (EnumAcceptability.ALL == enumAcceptability) {
			return search(matchTerm, enumState, semanticTagList, returnLimit, groupByConcept,refsetId,parentIdList,excludeConcept);
		}
		PropertyReader.loadSystemProperties();
		int returnlimit = -1;


		semanticTagList=this.validateSemanticTag(semanticTagList);
		if(semanticTagList==null)
			return output;

		returnlimit = Integer.parseInt(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT));
		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		queryParams.put(Constants.SEMANTIC_TAG, semanticTagList);
		queryParams.put(Constants.ACCEPTABILITY,Arrays.asList(enumAcceptability.name()));
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));


		Set<CompositeDescription> searchedDescriptions = searchAgent.search(queryParams,true);
		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		if(groupByConcept)
		{
			searchedDescriptions = processForGroupByConcept(searchedDescriptions);
		}

		if (-1 >= returnLimit || returnlimit <= returnLimit) {
			return searchedDescriptions;
		}

		if (null != searchedDescriptions) {
			for (CompositeDescription description : searchedDescriptions) {

				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description);

			}
		}

		return output;
	}


	public Set<CompositeDescription> search(String matchTerm, EnumState enumState, List<String> semanticTagList,
			EnumAcceptability enumAcceptability, int returnLimit, boolean groupByConcept, String refsetId,
			List<String> parentIdList, boolean fullConcept,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);
		Set<CompositeDescription> output = new LinkedHashSet<>();
		if (enumState == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (semanticTagList == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_SEMANTIC_TAG + semanticTagList;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (enumAcceptability == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_ACCEPTABILITY
					+ enumAcceptability;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}

		if (EnumAcceptability.ALL == enumAcceptability) {
			return search(matchTerm, enumState, semanticTagList, returnLimit, groupByConcept,refsetId,parentIdList,excludeConcept);
		}
		PropertyReader.loadSystemProperties();
		int returnlimit = -1;


		semanticTagList=this.validateSemanticTag(semanticTagList);
		if(semanticTagList==null)
			return output;

		returnlimit = Integer.parseInt(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT));
		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		queryParams.put(Constants.SEMANTIC_TAG, semanticTagList);
		queryParams.put(Constants.ACCEPTABILITY,Arrays.asList(enumAcceptability.name()));
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));


		Set<CompositeDescription> searchedDescriptions = searchAgent.search(queryParams,fullConcept);
		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		if(groupByConcept)
		{
			searchedDescriptions = processForGroupByConcept(searchedDescriptions);
		}

		if (-1 >= returnLimit || returnlimit <= returnLimit) {
			return searchedDescriptions;
		}

		if (null != searchedDescriptions) {
			for (CompositeDescription description : searchedDescriptions) {

				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description);

			}
		}

		return output;

	}

	/**
	 * Returns most matching suggestions for given term/text in SNOMED CT repository.
	 * @param matchTerm {@link String} term/text to be searched.
	 * @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link String} suggestions matching the given term/text.
	 */

	public Set<String> getSuggestions(String matchTerm,String refsetId,List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);
		Set<String> output = new LinkedHashSet<>();
		// This block added for not returning any suggestions if ConceptID/Desc
		// ID is input by user
		/**
		 * JAVA SCRIPT LONG LIMIT: +/-9007199254740992 JAVA LONG LIMIT: +/-
		 * 9223372036854775807 Sample SNOMED ID: 900000000000441000
		 */
		try {
			if (null != matchTerm) {
				matchTerm = matchTerm.trim();
				if (!matchTerm.isEmpty()) {
					Long.parseLong(matchTerm);
					return output;
				}

			}
		} catch (NumberFormatException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}

		int topReturnLimit = -1;

		PropertyReader.loadSystemProperties();
		topReturnLimit = Integer.parseInt(PropertyReader
				.getProperty(Constants.TOP_SUGGEST_RETURNLIMIT));

		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SUGGEST_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));

		Set<CompositeDescription> descriptions = searchAgent.search(queryParams,true);

		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			descriptions=processForParentIdSearch(descriptions, parentIdList,excludeConcept);
		}

		List<CompositeDescription> descriptionList=new ArrayList<>();

		descriptionList.addAll(descriptions);
		Collections.sort(descriptionList, new KeyBasedComparator(matchTerm));

		if (null != descriptionList) {
			for (Description description : descriptionList) {
				if (output.size() >= topReturnLimit) {
					break;
				}
				output.add(description.getTerm());
			}
		}
		return output;
	}

	/**
	 * Returns limited best matching suggestions for given term/text in SNOMED CT repository.
	 * @param matchTerm {@link String} term/text to be searched in SNOMED CT repository.
	 * @param returnLimit Maximum number of matching terms to be fetched.
	 * @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link String} matching the given term/text.
	 */

	public Set<String> getSuggestions(String matchTerm, int returnLimit,String refsetId, List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);
		Set<String> output = new LinkedHashSet<>();
		// This block added for not returning any suggestions if ConceptID/Desc
		// ID is input by user
		/**
		 * JAVA SCRIPT LONG LIMIT: +/-9007199254740992 JAVA LONG LIMIT: +/-
		 * 9223372036854775807 Sample SNOMED ID: 900000000000441000
		 */
		try {
			if (null != matchTerm) {
				matchTerm = matchTerm.trim();
				if (!matchTerm.isEmpty()) {
					Long.parseLong(matchTerm);
					return output;
				}

			}
		} catch (NumberFormatException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		int allReturnLimit = -1;
		int topReturnLimit = 10;

		PropertyReader.loadSystemProperties();
		topReturnLimit = Integer.parseInt(PropertyReader
				.getProperty(Constants.TOP_SUGGEST_RETURNLIMIT));
		allReturnLimit = Integer.parseInt(PropertyReader
				.getProperty(Constants.SUGGEST_RETURNLIMIT));

		Set<CompositeDescription> searchedDescriptions = search(matchTerm, allReturnLimit, false, refsetId,parentIdList,excludeConcept); //check

		List<CompositeDescription> descriptionList=new ArrayList<>();

		descriptionList.addAll(searchedDescriptions);
		Collections.sort(descriptionList, new KeyBasedComparator(matchTerm));

		if (-1 >= returnLimit || topReturnLimit < returnLimit) {
			returnLimit = topReturnLimit;
		}

		if (null != descriptionList) {
			for (Description description : descriptionList) {
				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description.getTerm());
			}
		}

		return output;
	}

	/**
	 * Returns most matching suggestions for term/text in the SNOMED CT repository based on provided component state (active, inactive, both).
	 * by the user.
	 * @param matchTerm {@link String} term/text to be searched in SNOMED CT repository.
	 * @param enumState {@link EnumState} State of a component.<br>
	 *            If enumState is,<br>
	 *  		  active - It will return only active Components.<br>
	 * 			  inactive - It will return only inactive Components.<br>
	 * 			  both - It will return both active and inactive Components.<br>
	 * @param returnLimit Maximum number of matching terms to be fetched.
	 * @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link String} matching the given term/text.
	 */

	public Set<String> getSuggestions(String matchTerm, EnumState enumState,
			int returnLimit,String refsetId,List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);

		Set<String> output = new LinkedHashSet<>();

		if (enumState == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}
		if (EnumState.BOTH == enumState) {
			return getSuggestions(matchTerm, returnLimit,refsetId,parentIdList,excludeConcept);
		}


		// This block added for not returning any suggestions if ConceptID/Desc
		// ID is input by user
		/**
		 * JAVA SCRIPT LONG LIMIT: +/-9007199254740992 JAVA LONG LIMIT: +/-
		 * 9223372036854775807 Sample SNOMED ID: 900000000000441000
		 */
		try {
			if (null != matchTerm) {
				matchTerm = matchTerm.trim();
				if (!matchTerm.isEmpty()) {
					Long.parseLong(matchTerm);
					return output;
				}
			}
		} catch (NumberFormatException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}

		int topReturnLimit = 10;

		PropertyReader.loadSystemProperties();
		topReturnLimit = Integer.parseInt(PropertyReader
				.getProperty(Constants.TOP_SUGGEST_RETURNLIMIT));


		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SUGGEST_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));

		Set<CompositeDescription> searchedDescriptions = searchAgent
				.search(queryParams,true);

		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}
		/**
		 * Modified to sort suggestions based on keyword
		 */
		List<CompositeDescription> descriptionList=new ArrayList<>();

		descriptionList.addAll(searchedDescriptions);
		Collections.sort(descriptionList, new KeyBasedComparator(matchTerm));

		if (-1 >= returnLimit || topReturnLimit < returnLimit) {
			returnLimit = topReturnLimit;
		}
		if (null != descriptionList) {
			for (CompositeDescription description : descriptionList) {
				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description.getTerm());

			}
		}

		return output;
	}

	/**
	 * Returns most matching suggestions for given term/text or concept id in the SNOMED CT repository based on provided component state, semantic tag.
	 * @param matchTerm {@link String} term/text or Concept ID to be searched in SNOMED CT repository.
	 * @param enumState {@link EnumState} State of a component.<br>
	 *            If enumState is,<br>
	 *  		  active - It will return only active Components.<br>
	 * 			  inactive - It will return only inactive Components.<br>
	 * 			  both - It will return both active and inactive Components.<br>
	 * @param enumSemanticTagList
	 *            {@link EnumSemanticTag} Refers to the Semantic Tag in which SNOMED CT term/text or concept id will be searched. <br>
	 *            If enumSemanticTag is,<br>
	 *            all - It will search SNOMED CT term in all the Semantic Tags.<br>
	 *            For other possible values please refer {@link EnumSemanticTag}.<br>
	 *            A list of {@link EnumSemanticTag} can also be provide in which search/suggest is to be perform.<br>
	 * @param returnLimit Maximum number of matching terms to be fetched.
	 * @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link String} matching the given term/text or Concept ID.
	 */

	public Set<String> getSuggestions(String matchTerm, EnumState enumState,
			List<String> semanticTagList, int returnLimit,String refsetId, List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);

		Set<String> output = new LinkedHashSet<>();
		if (enumState == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (semanticTagList == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_SEMANTIC_TAG + semanticTagList;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}

		semanticTagList=this.validateSemanticTag(semanticTagList);
		if(semanticTagList==null)
			return output;

		// This block added for not returning any suggestions if ConceptID/Desc
		// ID is input by user
		/**
		 * JAVA SCRIPT LONG LIMIT: +/-9007199254740992 JAVA LONG LIMIT: +/-
		 * 9223372036854775807 Sample SNOMED ID: 900000000000441000
		 */
		try {
			if (null != matchTerm) {
				matchTerm = matchTerm.trim();
				if (!matchTerm.isEmpty()) {
					Long.parseLong(matchTerm);
					return output;
				}
			}
		} catch (NumberFormatException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}

		int topReturnLimit = 10;

		PropertyReader.loadSystemProperties();
		topReturnLimit = Integer.parseInt(PropertyReader
				.getProperty(Constants.TOP_SUGGEST_RETURNLIMIT));

		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		if(!semanticTagList.contains(EnumSemanticTag.ALL.getValue()))
			queryParams.put(Constants.SEMANTIC_TAG, semanticTagList);
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SUGGEST_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));

		Set<CompositeDescription> searchedDescriptions = searchAgent
				.search(queryParams,true);

		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			searchedDescriptions=processForParentIdSearch(searchedDescriptions, parentIdList,excludeConcept);
		}

		List<CompositeDescription> descriptionList=new ArrayList<>();

		descriptionList.addAll(searchedDescriptions);
		Collections.sort(descriptionList, new KeyBasedComparator(matchTerm));

		if (-1 >= returnLimit || topReturnLimit < returnLimit) {
			returnLimit = topReturnLimit;
		}

		if (null != descriptionList) {
			for (Description description : descriptionList) {

				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description.getTerm());

			}
		}

		return output;

	}

	/**
	 * Returns most matching suggestions for given term/text or concept id in the SNOMED CT repository based on provided component state, semantic tag, acceptability.
	 * @param matchTerm {@link String} term/text or Concept ID to be searched in SNOMED CT repository.
	 * @param enumState {@link EnumState} State of a component.<br>
	 *            If enumState is,<br>
	 *  		  active - It will return only active Components.<br>
	 * 			  inactive - It will return only inactive Components.<br>
	 * 			  both - It will return both active and inactive Components.<br>
	 * @param enumSemanticTagList
	 *            {@link EnumSemanticTag} Refers to the Semantic Tag in which SNOMED CT term/text or concept id will be searched. <br>
	 *            If enumSemanticTag is,<br>
	 *            all - It will search SNOMED CT term in all the Semantic Tags.<br>
	 *            For other possible values please refer {@link EnumSemanticTag}.<br>
	 *            A list of {@link EnumSemanticTag} can also be provide in which search/suggest is to be perform.<br>
	 * @param enumAcceptability
	 *            {@link EnumAcceptability} Represents the type of description i.e. whether the search results contains preferred terms or
	 *            preferred terms other than FSN or only acceptable terms and so on.<br>
	 *            If enumAcceptability is, <br>
	 *            preferred - refers to all preferred description for a concept (including FSN). <br>
	 *  		  preferredexcludingfsn - refers to SNOMEDCT description for preferred terms excluding FSN.<br>
	 *  		  synonyms - refers to all description for a concept (excluding FSN).<br>
	 *  		  acceptable- refers to all description for a concept excluding preferred.<br>
	 *  		  all - refers to all description for a concept (both preferred and acceptable).<br>
	 * @param returnLimit Maximum number of matching terms to be fetched.
	 * @param refsetId Identifier of Refset if search is to be done from a specific Refset and null if search is to be done from whole SNOMED CT Terminology.
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @return Set of {@link String} matching the given term/text or Concept ID.
	 */

	public Set<String> getSuggestions(String matchTerm, EnumState enumState,
			List<String> semanticTagList, EnumAcceptability enumAcceptability, int returnLimit,String refsetId,List<String> parentIdList,boolean excludeConcept) {
		Logger logger = LogManager.getLogger(SearchService.class);
		Set<String> output = new LinkedHashSet<>();

		if (enumState == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_STATE + enumState;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (semanticTagList == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_SEMANTIC_TAG + semanticTagList;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		} else if (enumAcceptability == null) {
			String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
					+ Constants.CLASS_NAME + this.getClass().getName()
					+ Constants.NEW_LINE + ENUM_ACCEPTABILITY
					+ enumAcceptability;
			logger.error(LoggerUtility.Exception, strMessage);
			return output;
		}

		if (EnumAcceptability.ALL == enumAcceptability) {
			return getSuggestions(matchTerm, enumState, semanticTagList, returnLimit,refsetId,parentIdList,excludeConcept);
		}

		semanticTagList=this.validateSemanticTag(semanticTagList);
		if(semanticTagList==null)
			return output;

		// This block added for not returning any suggestions if ConceptID/Desc
		// ID is input by user

		if (matchTerm.matches(RANGE)) {
			return output;
		}

		int topReturnLimit = 10;
		PropertyReader.loadSystemProperties();
		topReturnLimit = Integer.parseInt(PropertyReader
				.getProperty(Constants.TOP_SUGGEST_RETURNLIMIT));


		HashMap<String, List<String>> queryParams = new HashMap<>();
		queryParams.put(Constants.SEARCH_TERM, Arrays.asList(matchTerm));
		queryParams.put(Constants.STATE, Arrays.asList(enumState.name()));
		if(!semanticTagList.contains(EnumSemanticTag.ALL.getValue()))
			queryParams.put(Constants.SEMANTIC_TAG,semanticTagList);
		queryParams.put(Constants.ACCEPTABILITY, Arrays.asList(enumAcceptability.name()));
		queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SUGGEST_RETURNLIMIT)));
		queryParams.put(Constants.REFSET_ID ,Arrays.asList(refsetId));

		Set<CompositeDescription> descriptions = searchAgent.search(queryParams,true);

		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			descriptions=processForParentIdSearch(descriptions, parentIdList,excludeConcept);
		}

		List<CompositeDescription> descriptionList=new ArrayList<>();

		descriptionList.addAll(descriptions);
		Collections.sort(descriptionList, new KeyBasedComparator(matchTerm));

		if (-1 >= returnLimit || topReturnLimit < returnLimit) {
			returnLimit = topReturnLimit;
		}

		if (null != descriptionList) {
			for (Description description : descriptionList) {

				if (output.size() >= returnLimit) {
					break;
				}
				output.add(description.getTerm());

			}
		}

		return output;
	}


	/**
	 * This method used for retrieving language refset values from LangRefsetEnum
	 * @return List of List {@link String} containing language refset values in it
	 */
	public List<List<String>> getLangRefset(){
		if(SearchService.langRefset.isEmpty()){
			List<String> langrefsetEnumElementList=null;
			for(EnumLangRefset element:EnumLangRefset.values()){
				langrefsetEnumElementList=new ArrayList<>();
				langrefsetEnumElementList.add(element.getId());
				langrefsetEnumElementList.add(element.getValue());
				SearchService.langRefset.add(langrefsetEnumElementList);
			}
		}
		return SearchService.langRefset;
	}

	/**
	 * Searches the simpleMapTarget of refsetComponentId provided .
	 * @param queryParams
	 * @return  SimpleMapRefsetResult mapped to the given Refset Component ID.
	 * @throws IOException
	 * @throws ParseException
	 * @throws org.apache.lucene.queryparser.classic.ParseException
	 */

	public SimpleMapRefsetResult searchSimpleMap(String refsetComponentId ) {
		Logger logger = LogManager.getLogger(SearchService.class);
		if(refsetComponentId!=null){
			try{
				SimpleMapRefsetResult simpleMapRefsetResult=  searchAgent.searchSimpleMap(refsetComponentId);
				if(simpleMapRefsetResult!=null && !("NO_MAP_FOUND".equalsIgnoreCase(simpleMapRefsetResult.getMapStatus())))
					return simpleMapRefsetResult;
				else{
					// else put the result message - No Map Found. It will be present in
					// the download-able report.
					simpleMapRefsetResult = new SimpleMapRefsetResult();
					simpleMapRefsetResult.setConceptId(Long.parseLong(refsetComponentId));
					simpleMapRefsetResult.setMapStatus("NO_MAP_FOUND");
					return simpleMapRefsetResult;
				}
			}catch (ParseException | IOException e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}catch (Exception e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
		}
		return null;


	}

	/**
	 * Searches the LOINC / SNOMEDCT code of code provided .
	 * @param queryParams
	 * @return Identifier mapped to the given Refset Component ID.
	 * @throws IOException
	 * @throws ParseException
	 * @throws org.apache.lucene.queryparser.classic.ParseException
	 */

	public Identifier searchLOINC(String id) {
		Logger logger = LogManager.getLogger(SearchService.class);
		if(id!=null){
			try{
				Identifier identifierObj = searchAgent.searchLOINC(id);
				if(identifierObj!=null)
					return identifierObj;
			}catch (ParseException | IOException e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}catch (Exception e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
		}
		return null;
	}

	/**
	 * Searches for alternate identifiers of a SNOMED concept.
	 * @param queryParams
	 * @return Identifier mapped to the given Refset Component ID.
	 * @throws IOException
	 * @throws ParseException
	 * @throws org.apache.lucene.queryparser.classic.ParseException
	 */

	public List<Identifier> searchAlternateIdentifiers(String id, String moduleId) {
		Logger logger = LogManager.getLogger(SearchService.class);
		if(id!=null){
			try{
				List<Identifier> identifierList = searchAgent.searchAlternateIdentifiers(id,moduleId);
				if(identifierList.size() > 0)
					return identifierList;
			}catch (ParseException | IOException e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}catch (Exception e){
				//Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
		}
		return null;
	}

	/**
	 * The method will return Set of Composite Descriptions such that one Description per Semantic tag for one Concept id.
	 * @param setCompositeDescription LinkedHashSet of {@link CompositeDescription} of matched terms.
	 * @return LinkedHashSet of {@link CompositeDescription} one Description per Semantic tag for one Concept id.
	 */
	private Set<CompositeDescription> processForGroupByConcept(Set<CompositeDescription> setCompositeDescription)
	{
		Set<CompositeDescription> outputGroupByConcept = new LinkedHashSet<>();
		ArrayList<String> lstUniqueConcept= new ArrayList<>();

		HashMap<String, CompositeDescription> hm = new HashMap<>();
		for (CompositeDescription cd : setCompositeDescription) {
			if(!lstUniqueConcept.contains(cd.getConceptId()))
			{
				outputGroupByConcept.add(cd);
				lstUniqueConcept.add(cd.getConceptId());
				hm.put(cd.getConceptId(), cd);
			}
			else if(!cd.getHierarchy().equalsIgnoreCase((hm.get(cd.getConceptId()).getHierarchy())))
			{
				outputGroupByConcept.add(cd);
			}
		}

		return outputGroupByConcept;
	}

	/**
	 * The method will return Set of Composite Descriptions such that one Description per Semantic tag for one Concept id.
	 * @param setCompositeDescription LinkedHashSet of {@link CompositeDescription} of matched terms.
	 * @param matchTerm String value of term to be searched.
	 * @param excludeConcept {boolean true/false} true= searching the concept/terms  other then respective  parent id ; false = searching the concept/terms within a respective parent id  the
	 * @return LinkedHashSet of {@link CompositeDescription} one Description per Semantic tag for one Concept id.
	 */
	private Set<CompositeDescription> processForParentIdSearch(Set<CompositeDescription> searchResultCompositeDescription, List<String> parentIdList,boolean excludeConcept)
	{
		ExploreService exploreService = new ExploreService();
		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			Set<Concept> allDescendantsSet = new LinkedHashSet<>();
			for (String parentId : parentIdList)
			{
				allDescendantsSet.addAll(exploreService.getAllDescendantConcepts(parentId));
			}
			Set<String> allDescendantsConceptIdSet = new LinkedHashSet<>();
			for (Concept cpt : allDescendantsSet) {
				allDescendantsConceptIdSet.add(cpt.getId());
			}
			Iterator<CompositeDescription> itr = searchResultCompositeDescription.iterator();
			while(itr.hasNext()) {
				String sctid = itr.next().getConceptId();
				if(!allDescendantsConceptIdSet.contains(sctid) && excludeConcept == false)
				{
					itr.remove();
				} else if(allDescendantsConceptIdSet.contains(sctid) && excludeConcept == true) {
					itr.remove();
				}
			}
			return searchResultCompositeDescription;
		}
		else
			return Collections.emptySet();
	}

	/**
	 * validateSemanticTag method used for validating semantic tags for any mistake in it
	 * @param semanticTagList
	 * @return List of {@link String} having semantic tag init for any wrong semantic tag it will return null
	 */
	private List<String> validateSemanticTag(List<String> semanticTagList){
		Logger logger = LogManager.getLogger(SearchService.class);
		PropertyReader.loadSystemProperties();
		//remove empty elements and convert others to lowercase
		Iterator<String> semanticTagIterator = semanticTagList.iterator();
		while (semanticTagIterator.hasNext()){
			if(semanticTagIterator.next().isEmpty())
				semanticTagIterator.remove();
			else
				semanticTagIterator.toString().trim().toLowerCase();
		}

		//get indexed semantic tag from sem index dir
		LookupService lookupService = new LookupService();
		Set<String> indexedSemanticTags=lookupService.getSemanticTags();

		//replace snomed rt ctv3 to snomed rt+ctv3
		if(semanticTagList.contains(SNOMED_RT) && semanticTagList.contains("ctv3")){
			semanticTagList.remove(SNOMED_RT);
			semanticTagList.remove("ctv3");
			semanticTagList.add("snomed rt+ctv3");
		}

		//validate semantic tags
		if(!indexedSemanticTags.containsAll(semanticTagList)){
			//identify wrong semantic tag
			for(String semanticTag:semanticTagList){
				if(!indexedSemanticTags.contains(semanticTag)&&!semanticTag.equalsIgnoreCase("all")){
					String strMessage = INVALID_PARAMETER + Constants.NEW_LINE
							+ Constants.CLASS_NAME + this.getClass().getName()
							+ Constants.NEW_LINE + "semantictag:" + semanticTag;
					logger.error(LoggerUtility.Exception, strMessage);
					return Collections.emptyList();
				}
			}

		}
		return semanticTagList;
	}


}


