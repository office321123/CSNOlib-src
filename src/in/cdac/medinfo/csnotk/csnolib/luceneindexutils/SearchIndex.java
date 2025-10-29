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
package in.cdac.medinfo.csnotk.csnolib.luceneindexutils;

import java.io.Serializable;

import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ACCEPTABILITY;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ACTIVE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CLASS_NAME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPTID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_CHECKPONT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_FSN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_STATE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DEFINITIONSTATUS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESCRIPTION_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESCRIPTION_MODID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESC_CHECKPONT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.HIERARCHY;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.INDEX_OFFSET;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IS_PREFERRED_TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MAX_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.NEW_LINE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFERENCEDCOMPONENT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFSET_ID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIP_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIP_TC_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEARCH_TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMANTIC_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMANTIC_TAG;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SIMPLE_MAP_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SIMPLE_MAP_TARGET;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.STATE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TCINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TOTAL_HIT_THRESHOLD;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TYPEID;
//Identifier
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IDENTIFIER_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IDENTIFIER_RECORDS_COUNT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.EFFECTIVETIME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ALTERNATE_IDENTIFIER;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IDENTIFIER_SCHEME_ID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MODULEID;
import in.cdac.medinfo.csnotk.csnolib.model.Identifier;

import in.cdac.medinfo.csnotk.csnolib.commons.EnumState;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.search.TopScoreDocCollector;

import in.cdac.medinfo.csnotk.csnolib.commons.DBSchemaMapping;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumAcceptability;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumAcceptabilityId;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumCaseSignificance;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumComponent;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDefStatus;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDescType;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumLangRefset;
import in.cdac.medinfo.csnotk.csnolib.model.ComponentFactory;
import in.cdac.medinfo.csnotk.csnolib.model.CompositeDescription;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.RefSetMember;
import in.cdac.medinfo.csnotk.csnolib.model.SimpleMapRefsetGroup;
import in.cdac.medinfo.csnotk.csnolib.model.SimpleMapRefsetResult;
import in.cdac.medinfo.csnotk.csnolib.util.KeyBasedComparator;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;

/**
 * Implementation of document search functionality with Lucene version 8.7.0.
 * Search functionality is provided by this class.
 */
public class SearchIndex implements Serializable{

	private static final long serialVersionUID = 1L;
	public static final String LOINC_MODULEID = "11010000107";

	/**
	 * Searches for a particular input query in the index.
	 *
	 * @param query              input query i.e. the term to be searched.
	 * @param returnLimitPerPage returnLimit per page.
	 * @param inOrder            whether the results should be in order.
	 * @param refsetId           Identifier of Refset
	 * @return scoreDocs ScoreDoc array that contains list of top scoring results.
	 * @throws IOException if any error occurs while processing.
	 */
	public ScoreDoc[] search(Query query, int returnLimitPerPage, String refsetId) throws IOException {
		int indexOffset = INDEX_OFFSET;

		PropertyReader.loadSystemProperties();
		TopScoreDocCollector topScoreDocCollector = null;
		IndexReader indexReader = null;
		if (returnLimitPerPage == 0) {
			returnLimitPerPage = returnLimitPerPage + indexOffset;
			topScoreDocCollector = TopScoreDocCollector.create(returnLimitPerPage, TOTAL_HIT_THRESHOLD);
			if (refsetId == null)
				topScoreDocCollector = TopScoreDocCollector.create(DESCRIPTION_ALL_RECORDS, TOTAL_HIT_THRESHOLD);
			else if (refsetId.equalsIgnoreCase(RELATION_INDEX))
				topScoreDocCollector = TopScoreDocCollector.create(RELATIONSHIP_ALL_RECORDS, TOTAL_HIT_THRESHOLD);
			else if (refsetId.equalsIgnoreCase(TCINDEX)) {
				topScoreDocCollector = TopScoreDocCollector.create(RELATIONSHIP_TC_ALL_RECORDS, TOTAL_HIT_THRESHOLD);
			} else if (refsetId.equalsIgnoreCase(SEMINDEX)) {
				topScoreDocCollector = TopScoreDocCollector.create(SEMANTIC_ALL_RECORDS, TOTAL_HIT_THRESHOLD);
			} else if (refsetId.equalsIgnoreCase(IDENTIFIER_INDEX)) {
				//Not necessary
				topScoreDocCollector = TopScoreDocCollector.create(IDENTIFIER_RECORDS_COUNT, TOTAL_HIT_THRESHOLD);
			}
		} else {
			topScoreDocCollector = TopScoreDocCollector.create(returnLimitPerPage, TOTAL_HIT_THRESHOLD);
		}
		indexReader = LuceneUtility.getIndexReader(refsetId);
		if (indexReader != null)
			LuceneUtility.getIndexSearcher(indexReader).search(query, topScoreDocCollector);
		TopDocs topDocs = topScoreDocCollector.topDocs();
		return topDocs.scoreDocs;
	}

	/**
	 * Searches for the top matching descriptions.
	 *
	 * @param results  array of {@link ScoreDoc} elements.
	 * @param refsetId Identifier of Refset
	 * @return descriptions set of {@link CompositeDescription}s.
	 * @throws IOException              if any error occurs while processing.
	 * @throws java.text.ParseException
	 */
	public Set<CompositeDescription> getTopDescriptions(ScoreDoc[] results, String term, String refsetId,
			boolean fullConcept) throws IOException, java.text.ParseException {
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		Set<CompositeDescription> topDescriptions = null;
		List<CompositeDescription> list = new ArrayList<>();
		IndexSearcher indexSearcher = null;
		Document document = null;
		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(refsetId));

		if (!fullConcept) {
			for (int i = 0; i < results.length; i++) {
				document = indexSearcher.doc(results[i].doc);
				CompositeDescription description = new CompositeDescription();
				description.setId(document.get(ID));
				//Removing extra space added during index creation
				description.setTerm(document.get(TERM).replace("( ", "("));
				description.setConceptId(document.get(CONCEPTID));
				description.setConceptFsn(document.get(CONCEPT_FSN));
				list.add(description);
			}
		} else {
			for (int i = 0; i < results.length; i++) {

				document = indexSearcher.doc(results[i].doc);
				CompositeDescription description = new CompositeDescription();
				//Removing extra space added during index creation
				description.setTerm(document.get(TERM).replace("( ", "("));
				description.setId(document.get(ID));
				description.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
				description.setConceptId(document.get(CONCEPTID));
				description.setType(EnumDescType.getEnum(document.get(TYPEID)));
				description.setConceptState(document.get(CONCEPT_STATE));
				description.setConceptFsn(document.get(CONCEPT_FSN));
				description.setDefinitionStatus(document.get(DEFINITIONSTATUS));
				description.setLangCode(document.get(DBSchemaMapping.DESCRIPTION_LANGUAGE_CODE));
				description.setModuleId(document.get(DESCRIPTION_MODID));
				description.setHierarchy(document.get(HIERARCHY));
				description.setIsPreferredTerm(document.get(IS_PREFERRED_TERM));
				description.setTime(simpleDateFormat.parse(document.get(DBSchemaMapping.DESCRIPTION_EFFECTIVE_TIME)));
				description.setCaseSId(
						EnumCaseSignificance.getEnum(document.get(DBSchemaMapping.DESCRIPTION_CASE_SIGNIFICANCE_ID)));
				list.add(description);
			}
		}
		if (term != null && !term.isEmpty()) {
			Collections.sort(list, new KeyBasedComparator(term));
		}
		topDescriptions = new LinkedHashSet<>(list);
		return topDescriptions;
	}

	/**
	 * Searches for the matching descriptions on the basis of language preference
	 *
	 * @param results  array of {@link ScoreDoc} elements.
	 * @param refsetId Identifier of Refset
	 * @return descriptions set of {@link CompositeDescription}s.
	 * @throws IOException              if any error occurs while processing.
	 * @throws java.text.ParseException
	 */
	private Set<CompositeDescription> getLangDescriptions(ScoreDoc[] results, String term, String refsetId)
			throws IOException, java.text.ParseException {
		Set<CompositeDescription> topDescriptions = null;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		List<CompositeDescription> list = new ArrayList<>();
		IndexSearcher indexSearcher = null;
		Document document = null;
		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(refsetId));
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			CompositeDescription description = new CompositeDescription();
			//Removing extra space added during index creation
			description.setTerm(document.get(TERM).replace("( ", "("));
			description.setId(document.get(ID));
			description.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
			description.setConceptId(document.get(CONCEPTID));
			description.setType(EnumDescType.getEnum(document.get(TYPEID)));
			description.setConceptState(document.get(CONCEPT_STATE));
			description.setConceptFsn(document.get(CONCEPT_FSN));
			description.setDefinitionStatus(document.get(DEFINITIONSTATUS));
			description.setLangCode(document.get(DBSchemaMapping.DESCRIPTION_LANGUAGE_CODE));
			description.setModuleId(document.get(DESCRIPTION_MODID));
			description.setHierarchy(document.get(HIERARCHY));
			description.setIsPreferredTerm(document.get(IS_PREFERRED_TERM));
			description.setTime(simpleDateFormat.parse(document.get(DBSchemaMapping.DESCRIPTION_EFFECTIVE_TIME)));
			description.setCaseSId(
					EnumCaseSignificance.getEnum(document.get(DBSchemaMapping.DESCRIPTION_CASE_SIGNIFICANCE_ID)));

			RefSetMember refset = new RefSetMember();
			refset.setRefSetId(document.get(DBSchemaMapping.REFSETLANG_REFSET_ID));
			refset.setActiveStatus(Byte.parseByte(document.get(DBSchemaMapping.REFSETLANG_ACTIVE)));
			description.setRefSetLangMember(refset);

			if (EnumAcceptabilityId.PREFERRED.getValue()
					.equalsIgnoreCase(document.get(DBSchemaMapping.REFSETLANG_ACCEPTABILITY_ID)))
				description.setIsPreferredTerm("1");
			else
				description.setIsPreferredTerm("0");
			list.add(description);
		}
		if (term != null && !term.isEmpty()) {
			Collections.sort(list, new KeyBasedComparator(term));
		}

		topDescriptions = new LinkedHashSet<>(list);

		return topDescriptions;
	}

	/**
	 * Searches given term/text or concept id in the SNOMED CT repository based on
	 * provided component state, semantic tag, acceptability.
	 *
	 * @param queryParams Hashmap containing key value pair of search parameters on
	 *                    the basis of which search criteria will be decided.
	 *                    Parameters are as follows, <br>
	 *                    SearchTerm - {@link String} term/text or Concept ID to be
	 *                    searched in SNOMED CT repository.<br>
	 *                    <br>
	 *                    State - {@link EnumState} State of a component.<br>
	 *                    If enumState is,<br>
	 *                    active - It will return only active Components.<br>
	 *                    inactive - It will return only inactive Components.<br>
	 *                    both - It will return both active and inactive
	 *                    Components.<br>
	 *                    <br>
	 *                    SemanticTag - {@link EnumSemanticTag} Refers to the
	 *                    Semantic Tag in which SNOMED CT term/text or concept id
	 *                    will be searched. <br>
	 *                    If enumSemanticTag is,<br>
	 *                    all - It will search SNOMED CT term in all the Semantic
	 *                    Tags.<br>
	 *                    For other possible values please refer
	 *                    {@link EnumSemanticTag}.<br>
	 *                    <br>
	 *                    A list of {@link EnumSemanticTag} can also be provide in
	 *                    which search/suggest is to be perform.<br>
	 *                    Acceptability - {@link EnumAcceptability} Represents the
	 *                    type of description i.e. whether the search results
	 *                    contains preferred terms or preferred terms other than FSN
	 *                    or only acceptable terms and so on.<br>
	 *                    If enumAcceptability is, <br>
	 *                    all - refers to all description for a concept (both
	 *                    preferred and acceptable).<br>
	 *                    preferred - refers to all preferred description for a
	 *                    concept (including FSN). <br>
	 *                    preferredexcludingfsn - refers to SNOMEDCT description for
	 *                    preferred terms excluding FSN.<br>
	 *                    synonyms - refers to all description for a concept
	 *                    (excluding FSN).<br>
	 *                    acceptable- refers to all description for a concept
	 *                    excluding preferred.<br>
	 *                    <br>
	 *                    returnLimit/MaxRecords - Maximum number of matching terms
	 *                    to be fetched.<br>
	 *                    <br>
	 *                    groupByConcept - boolean value, if true, then method will
	 *                    return set of {@link CompositeDescription} which will
	 *                    contain one description from one concept.<br>
	 *                    <br>
	 *                    refsetId - Identifier of Refset from which search is to be
	 *                    done and null if search is to be done from whole SNOMED CT
	 *                    Terminology <br>
	 *                    <br>
	 * @return Set of {@link CompositeDescription} matching the given term/text or
	 *         Concept ID.<br>
	 */
	public Set<CompositeDescription> search(HashMap<String, List<String>> queryParams, boolean fullConcept) {
		Logger logger = LogManager.getLogger(SearchIndex.class);
		boolean searchOnID = false;
		Set<CompositeDescription> emptySet = Collections.emptySet();
		StringBuilder queryCriteria = new StringBuilder();
		String inputQuery = "";
		String strMaxRecords = "";
		String refsetId = null;
		int maxRecords = -1;

		if (queryParams.containsKey(REFSET_ID)) {
			refsetId = queryParams.get(REFSET_ID).get(0);
		}
		if (queryParams.containsKey(SEARCH_TERM)) {
			inputQuery = queryParams.get(SEARCH_TERM).get(0);
			if (null == inputQuery || inputQuery.trim().isEmpty()) {
				String strMessage = LuceneUtility.INVALID_PARAMETER + NEW_LINE + CLASS_NAME + this.getClass().getName() + NEW_LINE
						+ SEARCH_TERM + ":" + inputQuery;
				logger.error(LoggerUtility.Exception, strMessage);
				return emptySet;
			}
			//Since a space is added after parenthesis while indexing
			//We need to add a space while searching
			inputQuery = inputQuery.replace("(", "( ");
		}

		if (queryParams.containsKey(MAX_RECORDS)) {
			strMaxRecords = queryParams.get(MAX_RECORDS).get(0);
			int allReturnLimit = 10000;
			if (null == strMaxRecords || strMaxRecords.trim().isEmpty()) {
				String strMessage = LuceneUtility.INVALID_PARAMETER + NEW_LINE + CLASS_NAME + this.getClass().getName() + NEW_LINE
						+ MAX_RECORDS + ":" + strMaxRecords;
				logger.error(LoggerUtility.Exception, strMessage);
				return emptySet;

			}
			try {
				maxRecords = Integer.parseInt(strMaxRecords);
				PropertyReader.loadSystemProperties();
				allReturnLimit = Integer.parseInt(PropertyReader.getProperty("search.returnlimit"));
				if (maxRecords < 0 || maxRecords > allReturnLimit) {
					throw new ArithmeticException();
				}

			} catch (ArithmeticException e) {
				// Log the Exception
				String strMessage = LoggerUtility.createErrorMessage(e) + NEW_LINE + "INVALID PARAMETER : " + MAX_RECORDS + " should be between 0 to " + allReturnLimit
						+ NEW_LINE + MAX_RECORDS + ":" + strMaxRecords;
				logger.error(LoggerUtility.Exception, strMessage);
				return emptySet;
			} catch (NumberFormatException e) {
				// Log the Exception
				String strMessage = LoggerUtility.createErrorMessage(e) + NEW_LINE + LuceneUtility.INVALID_PARAMETER + NEW_LINE + CLASS_NAME + this.getClass().getName() + NEW_LINE
						+ MAX_RECORDS + ":" + strMaxRecords;
				logger.error(LoggerUtility.Exception, strMessage);
				return emptySet;
			}
		}

		if (queryParams.containsKey(STATE)) {
			String state = queryParams.get(STATE).get(0);
			if (null == state || state.trim().isEmpty()) {
				String strMessage = LuceneUtility.INVALID_PARAMETER + NEW_LINE + CLASS_NAME + this.getClass().getName() + NEW_LINE
						+ STATE + ":" + state;
				logger.error(LoggerUtility.Exception, strMessage);
				return emptySet;
			}

			if (!state.equalsIgnoreCase(EnumState.BOTH.name())) {
				if (EnumState.ACTIVE.name().equals(state)) {
					queryCriteria.append(" AND (" + ACTIVE + ":1" + LuceneUtility.AND + CONCEPT_STATE + ":1)");
				} else if (EnumState.INACTIVE.name().equals(state)) {
					queryCriteria.append(" AND (" + ACTIVE + ":0" + " OR " + CONCEPT_STATE + ":0)");
				}
			}
		}
		if (queryParams.containsKey(SEMANTIC_TAG)) {
			List<String> semantictagList = queryParams.get(SEMANTIC_TAG);

			if (null == semantictagList || semantictagList.isEmpty()) {
				String strMessage = LuceneUtility.INVALID_PARAMETER + NEW_LINE + CLASS_NAME + this.getClass().getName() + NEW_LINE
						+ SEMANTIC_TAG + ":" + semantictagList;
				logger.error(LoggerUtility.Exception, strMessage);
				return emptySet;
			}
			for (int i = 0; i < semantictagList.size(); i++)
				semantictagList.set(i, semantictagList.get(i).toLowerCase());
			if (!semantictagList.contains("all")) {
				String semantictag = "";
				queryCriteria.append(LuceneUtility.AND + "(");
				for (int i = 0; i < semantictagList.size(); i++) {
					semantictag = semantictagList.get(i);

					String[] semanticTagWords = null;
					Boolean isMultiWordSemanticTag = false;
					if (semantictag.split("\\s+").length > 1) {
						semanticTagWords = semantictag.split("\\s+");
						isMultiWordSemanticTag = true;
					} else if (semantictag.split("/").length > 1) {
						semanticTagWords = semantictag.split("/");
						isMultiWordSemanticTag = true;
					}

					if (0 == i) {

						if (isMultiWordSemanticTag) {
							queryCriteria.append("(");
							for (int count = 0; count < semanticTagWords.length; count++) {

								if (count == 0) {
									queryCriteria.append(HIERARCHY + ":" + semanticTagWords[count] + "*");
								} else if (count == semanticTagWords.length - 1) {
									queryCriteria.append(LuceneUtility.AND + HIERARCHY + ":*" + semanticTagWords[count]);
								} else {
									queryCriteria.append(LuceneUtility.AND + HIERARCHY + ":*" + semanticTagWords[count] + "*");
								}
							}
							queryCriteria.append(")");
						} else {
							queryCriteria.append(HIERARCHY + ":" + semantictag);
						}
					} else {
						if (isMultiWordSemanticTag) {
							queryCriteria.append(" OR " + "(");
							for (int count = 0; count < semanticTagWords.length; count++) {

								if (count == 0) {
									queryCriteria.append(HIERARCHY + ":" + semanticTagWords[count] + "*");
								} else if (count == semanticTagWords.length - 1) {
									queryCriteria.append(LuceneUtility.AND + HIERARCHY + ":*" + semanticTagWords[count]);
								} else {
									queryCriteria.append(LuceneUtility.AND + HIERARCHY + ":*" + semanticTagWords[count] + "*");
								}
							}
							queryCriteria.append(")");
						} else {
							queryCriteria.append(" OR " + HIERARCHY + ":" + semantictag);
						}
					}
				}
				queryCriteria.append(")");

			}
		}
		if (queryParams.containsKey(ACCEPTABILITY)) {
			String acceptability = queryParams.get(ACCEPTABILITY).get(0);
			if (null == acceptability || acceptability.trim().isEmpty()) {
				String strMessage = LuceneUtility.INVALID_PARAMETER + NEW_LINE + CLASS_NAME + this.getClass().getName() + NEW_LINE
						+ ACCEPTABILITY + ":" + acceptability;
				logger.error(LoggerUtility.Exception, strMessage);
				return emptySet;

			}
			if (EnumAcceptability.PREFERRED.name().equalsIgnoreCase(acceptability)) {
				queryCriteria.append(LuceneUtility.AND + IS_PREFERRED_TERM + ":1");
			} else if (EnumAcceptability.PREFERRED_EXCLUDING_FSN.name().equalsIgnoreCase(acceptability)) {
				queryCriteria.append(LuceneUtility.AND + IS_PREFERRED_TERM + ":1 AND " +
					TYPEID + ":" + EnumDescType.SYNONYM.getValue());
			} else if (EnumAcceptability.SYNONYMS.name().equalsIgnoreCase(acceptability)) {
				queryCriteria.append(LuceneUtility.AND + TYPEID + ":" + EnumDescType.SYNONYM.getValue());
			} else if (EnumAcceptability.ACCEPTABLE.name().equalsIgnoreCase(acceptability)) {
				queryCriteria.append(LuceneUtility.AND + IS_PREFERRED_TERM + ":0");
			}
		}
		if (queryParams.containsKey(DBSchemaMapping.REFSETLANG_REFSET_ID)) {
			String langRefset = queryParams.get(DBSchemaMapping.REFSETLANG_REFSET_ID).get(0);
			if (null == langRefset || langRefset.trim().isEmpty()
					|| langRefset.equalsIgnoreCase(EnumLangRefset.getEnum("all").getValue())) {
				queryCriteria.append(LuceneUtility.AND + DBSchemaMapping.REFSETLANG_ACTIVE + ":1");
			} else {
				queryCriteria.append(LuceneUtility.AND + DBSchemaMapping.REFSETLANG_REFSET_ID
					+ ":" + EnumLangRefset.getEnum(langRefset).getId() +
					LuceneUtility.AND + DBSchemaMapping.REFSETLANG_ACTIVE + ":1");
			}
		}

		inputQuery = inputQuery.trim();

		// following logic is top check whether search is on Concept ID or Term
		/**
		 * JAVA SCRIPT LONG LIMIT: +/-9007199254740992 JAVA LONG LIMIT: +/-
		 * 9223372036854775807 Sample SNOMED ID: 900000000000441000
		 */
		try {
			if (null != inputQuery && !inputQuery.isEmpty()) {

				Long.parseLong(inputQuery);
				if (inputQuery.length() < 6) {
					searchOnID = false;
				} else {
					searchOnID = true;
				}

			}
		} catch (NumberFormatException nfe) {
			searchOnID = false;
		}

		String originalTerm = inputQuery;
		ScoreDoc[] results = null;
		QueryParser queryParser = null;

		if (searchOnID) {
			String manipulate = originalTerm;
			// ask here
			String checkPoint = manipulate.substring(manipulate.length() - 2, manipulate.length() - 1);
			if (checkPoint.equalsIgnoreCase(CONCEPT_CHECKPONT)) {
				queryParser = new QueryParser(CONCEPTID, LuceneUtility.getAnalyzer());
			} else if (checkPoint.equalsIgnoreCase(DESC_CHECKPONT)) {
				queryParser = new QueryParser(ID, LuceneUtility.getAnalyzer());
			} else {
				return emptySet;
			}
		} else {
			/*
			 * Earlier no results were shown for search terms that included 'of' or 'and'.
			 * for example- if 'tuberculosis of' or 'heart and' were searched, 0 results
			 * were returned. Lucene search also failed for search terms that include
			 * special characters (Example-No results were produced for search term-
			 * 'jaggery(substanc' in CSNOCtrl. But results were shown for
			 * 'jaggery(substance)'.Search did not function properly when special characters
			 * were included). Thus, all these cases are now checked and the input query is
			 * manipulated so as to produce proper results. Stop words like -'and',
			 * 'to','the' and 'of' are replaced by space and special characters are removed
			 * from the search term. Examples- 'x-ray of hand' is replaced by 'x-ray hand'
			 * 'x-ray of' is replaced by 'x-ray' 'sinusitis(&acute)' is replaced by
			 * 'sinusitis acute' Tried with lucene 5.3 also, but it also fails for these
			 * cases
			 */

			try {
				inputQuery = inputQuery.toLowerCase();
				String[] specialCharacters = { "\"", ":", "/", "^", "$", "%", "{", "}", "[", "]", "(", ")", ".", "*",
						"+", "?", "|", "<", ">", "-", "&", ",", "!" };
				for (int i = 0; i < specialCharacters.length; i++) {
					if (inputQuery.contains(specialCharacters[i])) {
						inputQuery = inputQuery.replace(specialCharacters[i], "\\" + specialCharacters[i]);
					}
				}
				String[] searchdKeyword = inputQuery.split(" ");
				String finalQuery = "";
				for (int i = 0; i < searchdKeyword.length; i++) {
					searchdKeyword[i] = searchdKeyword[i] + "*";
				}
				for (String string : searchdKeyword) {
					finalQuery = finalQuery + string + " ";
				}
				inputQuery = finalQuery;
			} catch (Exception ex) {
				// Log the Exception
                logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(ex));
			}
			queryParser = new QueryParser(TERM, LuceneUtility.getAnalyzer());
		}
		queryParser.setDefaultOperator(QueryParser.Operator.AND);
		queryParser.setAllowLeadingWildcard(true);

		try {
			if (inputQuery != null) // 3DEC2015
			{
				Query query = null;
				// input query and queryCriteria
				query = queryParser.parse(inputQuery + queryCriteria.toString());
				results = this.search(query, Integer.parseInt(strMaxRecords), refsetId);
				if (results.length == 0) {
					String[] searchdKeyword = inputQuery.split(" ");
					String finalQuery = "";
					for (int i = 0; i < searchdKeyword.length; i++) {
						searchdKeyword[i] = "*" + searchdKeyword[i];
					}
					for (String string : searchdKeyword) {
						finalQuery = finalQuery + string + " ";
					}
					inputQuery = finalQuery;

					queryParser = new QueryParser(TERM, LuceneUtility.getAnalyzer());
					queryParser.setDefaultOperator(QueryParser.Operator.AND);
					queryParser.setAllowLeadingWildcard(true);
					query = queryParser.parse(inputQuery + queryCriteria.toString());
					results = this.search(query, Integer.parseInt(strMaxRecords), refsetId);
				}

				if (!queryParams.containsKey(DBSchemaMapping.REFSETLANG_REFSET_ID))
					return getTopDescriptions(results, originalTerm, refsetId, fullConcept);
				else
					return getLangDescriptions(results, originalTerm, refsetId);

			}
		} catch (ParseException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		} catch (java.text.ParseException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		} catch (IOException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		} catch (Exception e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return emptySet;
	}

	/**
	 * Searches given conceptId in the SNOMED CT repository<br>
	 *
	 * @param conceptId String it will search on the basis of given conceptId and
	 *                  also use for checking the entered conceptId is valid or
	 *                  not<br>
	 * @return Object of {@link Concept} respected to given conceptId
	 * @throws ParseException
	 */
	public Concept search(final String conceptId) throws IOException, java.text.ParseException, ParseException {
		if (conceptId == null)
			return null;
		Concept concept = (Concept) ComponentFactory.getInstance().getComponent(EnumComponent.CONCEPT, null);
		PropertyReader.loadSystemProperties();
		final String inputQuery = CONCEPTID;
		QueryParser queryParser = new QueryParser(inputQuery, LuceneUtility.getAnalyzer());
		StringBuilder queryCriteria = new StringBuilder(" " + inputQuery + ":" + conceptId);
		if (inputQuery != null) // 3DEC2015
		{
			Query query = null;
			ScoreDoc[] results = null;
			query = queryParser.parse(queryCriteria.toString().trim());
			results = this.search(query, 100, null);
			CompositeDescription compositeDescription = new ArrayList<CompositeDescription>(
					getTopDescriptions(results, conceptId, null, true)).get(0);
			concept.setActiveStatus(Byte.parseByte(compositeDescription.getConceptState()));
			concept.setFullySpecifiedName(compositeDescription.getConceptFsn());
			concept.setModuleId(compositeDescription.getModuleId());
			concept.setTime(compositeDescription.getTime());
			concept.setDefinitionStatusId(EnumDefStatus.getEnum(compositeDescription.getDefinitionStatus()));
			concept.setId(compositeDescription.getConceptId());
		}
		return concept;
	}

	/**
	 * Searches the simpleMapTarget of refsetComponentId provided .
	 *
	 * @param queryParams
	 * @return SimpleMapRefsetResult mapped to the given Refset Component ID.
	 * @throws IOException
	 * @throws ParseException
	 * @throws org.apache.lucene.queryparser.classic.ParseException
	 */
	public SimpleMapRefsetResult searchSimpleMap(String refsetComponentId)
			throws java.text.ParseException, IOException, ParseException {

		if (refsetComponentId == null)
			return null;

		SimpleMapRefsetResult SimpleMapRefsetResult = new SimpleMapRefsetResult();
		PropertyReader.loadSystemProperties();
		final String inputQuery = REFERENCEDCOMPONENT + CONCEPTID;
		QueryParser queryParser = new QueryParser(inputQuery, LuceneUtility.getAnalyzer());
		StringBuilder queryCriteria = new StringBuilder(inputQuery + ":" + refsetComponentId + LuceneUtility.AND + ACTIVE + ":1");
		SimpleMapRefsetResult.setMapStatus("NO_MAP_FOUND");
		if (inputQuery != null) {
			Query query = null;
			ScoreDoc[] results = null;
			query = queryParser.parse(queryCriteria.toString().trim());
			results = this.search(query, 100, SIMPLE_MAP_INDEX);
			SimpleMapRefsetGroup simpleMapRefsetGroup = new SimpleMapRefsetGroup();
			List<String> mapTargetCodes = (new ArrayList<String>());
			Document document = null;
			IndexSearcher indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(SIMPLE_MAP_INDEX));

			for (int i = 0; i < results.length; i++) {
				document = indexSearcher.doc(results[i].doc);
				SimpleMapRefsetResult.setConceptId(Long.parseLong(document.get(REFERENCEDCOMPONENT + CONCEPTID)));
				SimpleMapRefsetResult.setMapStatus("MAP_FOUND");
				mapTargetCodes.add("mapTarget : " + document.get(SIMPLE_MAP_TARGET));
				simpleMapRefsetGroup.setSimpleMappedTargetCodes(mapTargetCodes);
				SimpleMapRefsetResult.setSimpleMapRefsetGroup(simpleMapRefsetGroup);
			}
		}
		return SimpleMapRefsetResult;

	}

	/**
	 * Searches the LOINC code / SNOMED ID of code provided .
	 *
	 * @param queryParams
	 * @return Identifier mapped to the given code.
	 * @throws IOException
	 * @throws ParseException
	 * @throws org.apache.lucene.queryparser.classic.ParseException
	 */
	public Identifier searchLOINC(String id)
			throws java.text.ParseException, IOException, ParseException {

		Logger logger = LogManager.getLogger(SearchIndex.class);
		if (id == null)
			return null;

		//SNOMED Code
		String fieldToQuery = REFERENCEDCOMPONENT + ID;
		//LOINC Code
		if(id.contains("-"))
			fieldToQuery = ALTERNATE_IDENTIFIER;
		QueryParser queryParser = new QueryParser(fieldToQuery, LuceneUtility.getAnalyzer());
		StringBuilder queryCriteria = new StringBuilder(fieldToQuery + ":" + id + LuceneUtility.AND + MODULEID + ":" + LOINC_MODULEID);
		ScoreDoc[] results = null;
		Query query = null;
		query = queryParser.parse(queryCriteria.toString().trim());
		results = this.search(query, 100, IDENTIFIER_INDEX);
		//If no result, return null
		if(results.length == 0)
			return null;
		Document document = null;
		IndexSearcher indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(IDENTIFIER_INDEX));
		Identifier identifierObj = new Identifier();
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			identifierObj.setAlternateIdentifier(document.get(ALTERNATE_IDENTIFIER));
			identifierObj.setTime(simpleDateFormat.parse(document.get(EFFECTIVETIME)));
			identifierObj.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
			identifierObj.setModuleId(document.get(MODULEID));
			identifierObj.setReferencedComponentId(Long.parseLong(document.get(REFERENCEDCOMPONENT + ID)));
			identifierObj.setIdentifierSchemeId(Long.parseLong(document.get(IDENTIFIER_SCHEME_ID)));
		}
		return identifierObj;

	}

	/**
	 * Searches for alternate identifiers of a SNOMED concept.
	 *
	 * @param queryParams
	 * @return Identifier mapped to the given code.
	 * @throws IOException
	 * @throws ParseException
	 * @throws org.apache.lucene.queryparser.classic.ParseException
	 */
	public List<Identifier> searchAlternateIdentifiers(String id, String moduleId)
			throws java.text.ParseException, IOException, ParseException {

		Logger logger = LogManager.getLogger(SearchIndex.class);
		List<Identifier> identifierList = new ArrayList<>();
		if (id == null)
			return null;

		//SNOMED Code
		String fieldToQuery = REFERENCEDCOMPONENT + ID;
		QueryParser queryParser = new QueryParser(fieldToQuery, LuceneUtility.getAnalyzer());
		StringBuilder queryCriteria = null;
		if(moduleId == null)
			queryCriteria = new StringBuilder(fieldToQuery + ":" + id);
		else
			queryCriteria = new StringBuilder(fieldToQuery + ":" + id + LuceneUtility.AND + MODULEID + ":" + moduleId);
		ScoreDoc[] results = null;
		Query query = null;
		query = queryParser.parse(queryCriteria.toString().trim());
		results = this.search(query, 100, IDENTIFIER_INDEX);
		//If no result, return null
		if(results.length == 0)
			return null;
		Document document = null;
		IndexSearcher indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(IDENTIFIER_INDEX));
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			Identifier identifierObj = new Identifier();
			identifierObj.setAlternateIdentifier(document.get(ALTERNATE_IDENTIFIER));
			identifierObj.setTime(simpleDateFormat.parse(document.get(EFFECTIVETIME)));
			identifierObj.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
			identifierObj.setModuleId(document.get(MODULEID));
			identifierObj.setReferencedComponentId(Long.parseLong(document.get(REFERENCEDCOMPONENT + ID)));
			identifierObj.setIdentifierSchemeId(Long.parseLong(document.get(IDENTIFIER_SCHEME_ID)));
			identifierList.add(identifierObj);
		}
		return identifierList;

	}

}
