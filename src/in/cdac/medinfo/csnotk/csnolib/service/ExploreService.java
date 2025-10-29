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

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import in.cdac.medinfo.csnotk.csnolib.luceneindexutils.ExploreIndex;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumAcceptability;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDirection;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumRelationshipType;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumState;
import in.cdac.medinfo.csnotk.csnolib.model.CompositeDescription;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.RelationshipTC;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;
//ECL
import in.cdac.medinfo.csnotk.csnolib.ecl.ExpressionConstraintLanguageService;
import in.cdac.medinfo.csnotk.csnolib.ecl.constraint.SConstraint;
import org.snomed.langauges.ecl.ECLException;


/**
 * Provides the basic methods to query the SNOMED CT repository for finding
 * ancestors and descendants of a concept. Also provides methods to process
 * ECL queries.
 */
public class ExploreService implements Serializable{
	private static final long serialVersionUID = 1L;
	private static final String RANGE= "[0-9]*";
	private ExploreIndex exploreAgent = new ExploreIndex();


	/**
	 * Returns a {@link Set} of all Descendants {@link Concept}s for given concept identifier.
	 * @param id SNOMED CT concept identifier.
	 * @return Set of {@link Concept}s.
	 */

	public Set<Concept> getAllDescendantConcepts(String id) {
		Logger logger = LogManager.getLogger(ExploreService.class);
		if (null == id || !id.matches(RANGE))
			return Collections.emptySet();
		else {
			try {
				return exploreAgent.searchTC(id);
			} catch (ParseException e) {
				// Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}catch (Exception e) {
				// Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
		}

		return Collections.emptySet();
	}


	/**
	 * Searches for the immediate children descriptions.
	 *@param conceptId
	 *				Concept Id whose immediate children to search
	 * @return Set of {@link RelationshipTC} matching the given Concept ID.<br>
	 * @throws java.text.ParseException
	 */

	public Set<RelationshipTC> getIsARelationshipsWithCount(String conceptId)
	{
		Logger logger = LogManager.getLogger(ExploreService.class);
		PropertyReader.loadSystemProperties();
		Set<RelationshipTC> lstrelationships = null;
		if (null == conceptId || !conceptId.matches(RANGE))
			return Collections.emptySet();
		else {
			try
			{

				lstrelationships =exploreAgent.getIsARelationshipsWithCount(conceptId) ;

			}
			catch (Exception e) {
				// Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
			return lstrelationships;
		}
	}

	/**
	 * Returns a {@link Set} of all Ancester {@link Concept}s for given concept identifier.
	 * @param id SNOMED CT concept identifier.
	 * @return Set of {@link Concept}s.
	 */
	public Set<Concept> getAllAncestorConcepts(String id) {
		Logger logger = LogManager.getLogger(ExploreService.class);
		LookupService lookupService = new LookupService();
		Set<Concept>ancestorSet=new HashSet<>();
		boolean flag=true;
		if (null == id || !id.matches(RANGE))
			return Collections.emptySet();
		else {
			Set<Concept>iteratorSet=new HashSet<>();
			Set<Concept>subSet=new HashSet<>();

			try {
				if(ancestorSet.isEmpty()) {
					ancestorSet=lookupService.getRelations(id,EnumRelationshipType.IS_A.getValue(), EnumDirection.SOURCE);
					iteratorSet.addAll(ancestorSet);
				}
				if(!iteratorSet.isEmpty()){
					while(subSet!=null) {
						for(Concept conceptId:iteratorSet) {
							subSet.addAll(lookupService.getRelations(conceptId.getId(),EnumRelationshipType.IS_A.getValue(), EnumDirection.SOURCE));
							ancestorSet.addAll(subSet);
						}
						iteratorSet=subSet;
						for(Concept c:subSet) {
							if(c.getId().contains("138875005")) {
								flag=false;
								subSet=null;
								break;
							}
						}
						if(flag)
							subSet=new HashSet<>();
					}
				}

			}catch (Exception e) {
				// Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
		}
		for(Concept c:ancestorSet) {
			if(c.getId().equals("138875005"))
			{ancestorSet.remove(c);
			break;}
		}
		return ancestorSet;
	}

	/**
	 * Checks validity of concept IDs (must be present in Index and active) in ECL object.
	 * @param expressionConstraint {@link SConstraint} Object form of ECL query
	 */
	private void validateConceptIds(SConstraint expressionConstraint) {
		Set<String> conceptIds = expressionConstraint.getConceptIds();
		SearchService searchService = new SearchService();
		//Searching for invalid IDs
		List<String> invalidConceptIds = new ArrayList<>();
		for (String conceptId : conceptIds) {
			//Based on Validate API
			Set<CompositeDescription> compositDescription = searchService.search(conceptId, EnumState.getEnum("active"),
					Arrays.asList("all"), EnumAcceptability.getEnum("all"), -1, false, null, null,
					Boolean.parseBoolean("true"), false);
			if (compositDescription.isEmpty()) {
				invalidConceptIds.add(conceptId);
			}
		}
		//Invalidity check
		if (!invalidConceptIds.isEmpty()) {
			//Based on Snowstorm's error handling
			throw new IllegalArgumentException(String.format("Concepts in the ECL request do not exist or are inactive : %s.",
					invalidConceptIds));
		}
	}

	/**
	 * Checks if term is present in concept ID or term (preferredName or FSN).
	 * @param Set of {@link Concept}s.
	 * @param term String to match.
	 * @return Set of {@link Concept}s.
	 */
	private Set<Concept> filterEclResultByTerm(Set<Concept> eclResult, String term) {
		Set<Concept> filteredResult = new HashSet<>();
		//To make search case insensitive
		term = term.toLowerCase();
		for (Concept concept : eclResult) {
			if( concept.getId().equalsIgnoreCase(term) ||
					concept.getPreferredName().toLowerCase().contains(term) ||
					concept.getFullySpecifiedName().toLowerCase().contains(term)) {
				filteredResult.add(concept);
			}
		}
		return filteredResult;
	}

	/**
	 * Parses ECL query and fetches result.
	 * @param ecl {@link String} ECL query.
	 * @param term Filter result based on given {@link String}.
	 * @return Set of {@link Concept}s.
	 */
	public Set<Concept> executeEcl(String ecl, String term){
		//Step 1 : String to Object (Parse)
		ExpressionConstraintLanguageService eclAgent = new ExpressionConstraintLanguageService();
		//Step 2 : Validate
		try {
			validateConceptIds(eclAgent.doGetConstraint(ecl));
		} catch (ECLException eclException) {
			throw new IllegalArgumentException(String.format("ECL syntax error. %s", eclException.getMessage()));
		}
		//Step 3 : Parsing ECL
		Set<Concept> eclResponse = null;
		eclResponse = eclAgent.getEclConstraints(ecl);
		term = term.trim();
		if ( term != null && !term.equalsIgnoreCase("")) {
			eclResponse = filterEclResultByTerm(eclResponse, term);
		}
		return eclResponse;
	}

}


