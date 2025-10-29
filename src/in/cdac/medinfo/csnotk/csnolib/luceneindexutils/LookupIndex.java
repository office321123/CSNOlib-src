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

import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ACTIVE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ATTRIBUTE_TYPE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CHARACTERISTICTYPEID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CLASS_NAME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPTID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_FSN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DATA_DIR;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DEFINITIONSTATUS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESTINATION;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.EFFECTIVETIME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.HIERARCHY;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MODIFIERID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MODULEID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.NEW_LINE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.PREFERRED_NAME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIPGROUP;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIP_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_TYPE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_TYPE_ALL;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_TYPE_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REL_TYPE_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMANTIC_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMANTIC_TAG;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SOURCE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TYPE;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.apache.lucene.document.Document;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;

import in.cdac.medinfo.csnotk.csnolib.commons.EnumCharacteristicType;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumComponent;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDefStatus;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDirection;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumModifier;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumProperties;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumRelationshipType;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumSemanticTag;
import in.cdac.medinfo.csnotk.csnolib.model.ComponentFactory;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.Relationship;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;

//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;

/**
 * Implementation of document search functionality with Lucene version 8.7.0.
 * for lookup API functionality is provided by this class.
 */
public class LookupIndex implements Serializable{

	private static final long serialVersionUID = 1L;

	/**
	 * Sets the common properties of some of the objects
	 * used in getRelationships().
	 *
	 * @param document           - Object of {@link Document} used to fetch details
	 *                             from the indexes<br>
	 * @param sourceConcept      - Object of {@link Concept} whose properties
	 *                             needs to be set.<br>
	 * @param relationship       - Object of {@link Relationship} whose properties
	 *                             needs to be set.<br>
	 * @param typeConcept        - Object of {@link Concept} whose properties
	 *                             needs to be set only when the parameter is not null<br>
	 * @throws java.text.ParseException
	 *
	 */
    private void commonConfigForGetRelationships(Document document, Concept sourceConcept, Relationship relationship, Concept typeConcept) throws java.text.ParseException {
    	SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
        sourceConcept.setId(document.get(SOURCE + CONCEPTID));
        sourceConcept.setFullySpecifiedName(document.get(SOURCE + CONCEPT_FSN));
        sourceConcept.setPreferredName(document.get(SOURCE + PREFERRED_NAME));
        sourceConcept.setActiveStatus(Byte.parseByte(document.get(SOURCE + ACTIVE)));
        sourceConcept.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(SOURCE + DEFINITIONSTATUS)));
        sourceConcept.setTime(simpleDateFormat.parse(document.get(SOURCE + EFFECTIVETIME)));
        sourceConcept.setModuleId(document.get(SOURCE + MODULEID));
        relationship.setSourceConcept(sourceConcept);
        relationship.setRelationshipGroup(Integer.parseInt(document.get(RELATIONSHIPGROUP)));
        relationship.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
        if(typeConcept!=null) {
        	relationship.setModuleId(document.get(MODULEID));
			relationship.setTime(simpleDateFormat.parse(document.get(EFFECTIVETIME)));
            typeConcept.setId(document.get(TYPE + CONCEPTID));
            typeConcept.setFullySpecifiedName(document.get(TYPE + CONCEPT_FSN));
            typeConcept.setPreferredName(document.get(TYPE + PREFERRED_NAME));
            typeConcept.setActiveStatus(Byte.parseByte(document.get(TYPE + ACTIVE)));
            typeConcept.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(TYPE + DEFINITIONSTATUS)));
            typeConcept.setTime(simpleDateFormat.parse(document.get(SOURCE + EFFECTIVETIME)));
            typeConcept.setModuleId(document.get(SOURCE + MODULEID));
            relationship.setType(typeConcept);
            relationship.setModifierId(EnumModifier.getEnum(document.get(MODIFIERID)));
            relationship.setCharacteristicTypeId(EnumCharacteristicType.getEnum(document.get(CHARACTERISTICTYPEID)));
        }
    }

	/**
	 * Searches given concept id in the SNOMED CT repository based on provided
	 * relationship type, direction.
	 *
	 * @param conceptId            - {@link String} Concept ID to be searched in
	 *                             SNOMED CT repository.<br>
	 * @param enumRelationshipType - {@link EnumRelationshipType} Type of
	 *                             relationship.<br>
	 *                             If enumRelationshipType is,<br>
	 *                             is a - It will return only "is a" relation type
	 *                             Components.<br>
	 *                             all - It will return only "all" relation type
	 *                             Components.<br>
	 *                             finding site - It will return only "finding site"
	 *                             relation type Components.<br>
	 * @param direction            - {@link EnumDirection} Relationship direction
	 *                             i.e whether the specified concept Id is the
	 *                             source or destination Possible values for
	 *                             directions is,<br>
	 *                             source - concept id is a source<br>
	 *                             destination - concept id is a destination
	 * @throws IOException If any error occurs while processing.
	 * @return List of {@link Relationship} matching the given parameter.<br>
	 * @throws java.text.ParseException
	 *
	 */
	private List<Relationship> getRelationships(ScoreDoc[] results, String attributeType)
			throws IOException, java.text.ParseException {
		List<Relationship> relationshipList = new ArrayList<>();
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		Document document = null;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		IndexSearcher indexSearcher = null;
		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(RELATION_INDEX));
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			if (attributeType.equals(ATTRIBUTE_TYPE) && document.get(ACTIVE).equals("1")) {
				Relationship relationship = (Relationship) componentFactory.getComponent(EnumComponent.RELATIONSHIP,
						null);
				Concept sourceConcept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
                commonConfigForGetRelationships(document,sourceConcept, relationship, null);
				relationshipList.add(relationship);
			} else if (document.get(DESTINATION + ACTIVE) == null && document.get(ACTIVE).equals("1")) {
				Relationship relationship = (Relationship) componentFactory.getComponent(EnumComponent.RELATIONSHIP,
						null);

				Concept sourceConcept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
				Concept typeConcept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
                commonConfigForGetRelationships(document, sourceConcept, relationship, typeConcept);

				Concept destinationConcept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
				destinationConcept.setId(document.get(DESTINATION + CONCEPTID));

				relationship.setConcreteRelationship(true);
				relationship.setDestinationConcept(destinationConcept);

				relationshipList.add(relationship);

			}

			else {
				if (document.get(ACTIVE).equals("1")) {
					Relationship relationship = (Relationship) componentFactory.getComponent(EnumComponent.RELATIONSHIP,
							null);

					Concept sourceConcept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
					Concept typeConcept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
                    commonConfigForGetRelationships(document, sourceConcept, relationship, typeConcept);

					Concept destinationConcept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
					destinationConcept.setId(document.get(DESTINATION + CONCEPTID));
					destinationConcept.setFullySpecifiedName(document.get(DESTINATION + CONCEPT_FSN));
					destinationConcept.setPreferredName(document.get(DESTINATION + PREFERRED_NAME));
					destinationConcept.setActiveStatus(Byte.parseByte(document.get(DESTINATION + ACTIVE)));
					destinationConcept
							.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(DESTINATION + DEFINITIONSTATUS)));
					destinationConcept.setTime(simpleDateFormat.parse(document.get(SOURCE + EFFECTIVETIME)));
					destinationConcept.setModuleId(document.get(SOURCE + MODULEID));
					relationship.setDestinationConcept(destinationConcept);

					relationshipList.add(relationship);
				}
			}
		}
		return relationshipList;
	}

	public List<Relationship> getRelationships(String conceptId, String relationshipType, EnumDirection directions) {
		Logger logger = LogManager.getLogger(LookupIndex.class);

		String inputQuery = null;
		StringBuilder queryCriteria = null;
		QueryParser queryParser = null;
		PropertyReader.loadSystemProperties();
		if (directions.getValue().equals(DESTINATION))
			inputQuery = DESTINATION + CONCEPTID;
		else
			inputQuery = SOURCE + CONCEPTID;
		queryParser = new QueryParser(inputQuery, LuceneUtility.getAnalyzer());
		if (relationshipType.equals(EnumRelationshipType.ALL.getValue()))
			queryCriteria = new StringBuilder(" " + inputQuery + ":" + conceptId);
		else {
			if (LuceneUtility.relationTypeMap.containsValue(relationshipType)) {
				for (String key : LuceneUtility.relationTypeMap.keySet()) {
					if (relationshipType.equals(LuceneUtility.relationTypeMap.get(key))) {
						relationshipType = key;
					}
				}
			} else {
				EnumRelationshipType relation = EnumRelationshipType.getEnumForValue(relationshipType.trim());
				relationshipType = relation.getId();
			}
			queryCriteria = new StringBuilder(
					" " + inputQuery + ":" + conceptId + LuceneUtility.AND + TYPE + CONCEPTID + ":" + relationshipType);
		}
		queryCriteria.append(LuceneUtility.AND + ACTIVE + ":1");
		queryParser.setDefaultOperator(QueryParser.Operator.AND);
		queryParser.setAllowLeadingWildcard(true);
		try {
			if (inputQuery != null) // 3DEC2015
			{
				Query query = null;
				ScoreDoc[] results = null;
				query = queryParser.parse(queryCriteria.toString().trim());
				if (directions.getValue().equalsIgnoreCase(DESTINATION))
					results = LuceneUtility.searchAgent.search(query, RELATIONSHIP_ALL_RECORDS, RELATION_INDEX);
				else
					results = LuceneUtility.searchAgent.search(query, Integer.parseInt(EnumProperties.SEARCH_RETURNLIMIT_VAL.getValue()),
							RELATION_INDEX);
				return getRelationships(results, "");
			}
		} catch (java.text.ParseException | ParseException | IOException  e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return Collections.emptyList();
	}

	public List<Relationship> getRelationships(String conceptId, EnumRelationshipType enumRelationshipType,
			EnumDirection directions) {
		Logger logger = LogManager.getLogger(LookupIndex.class);

		String inputQuery = null;
		StringBuilder queryCriteria = null;
		QueryParser queryParser = null;
		PropertyReader.loadSystemProperties();
		if (directions.getValue().equals(DESTINATION))
			inputQuery = DESTINATION + CONCEPTID;
		else
			inputQuery = SOURCE + CONCEPTID;
		queryParser = new QueryParser(inputQuery, LuceneUtility.getAnalyzer());
		if (enumRelationshipType == EnumRelationshipType.ALL)
			queryCriteria = new StringBuilder(" " + inputQuery + ":" + conceptId);
		else
			queryCriteria = new StringBuilder(" " + inputQuery + ":" + conceptId + LuceneUtility.AND + TYPE + CONCEPTID + ":"
					+ enumRelationshipType.getId());
		queryCriteria.append(LuceneUtility.AND + ACTIVE + ":1");
		queryParser.setDefaultOperator(QueryParser.Operator.AND);
		queryParser.setAllowLeadingWildcard(true);
		try {
			if (inputQuery != null) // 3DEC2015
			{
				Query query = null;
				ScoreDoc[] results = null;
				query = queryParser.parse(queryCriteria.toString().trim());
				if (directions.getValue().equalsIgnoreCase(DESTINATION))
					results = LuceneUtility.searchAgent.search(query, RELATIONSHIP_ALL_RECORDS, RELATION_INDEX);
				else
					results = LuceneUtility.searchAgent.search(query, Integer.parseInt(EnumProperties.SEARCH_RETURNLIMIT_VAL.getValue()),
							RELATION_INDEX);
				return getRelationships(results, "");
			}
		} catch (java.text.ParseException|ParseException |IOException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return Collections.emptyList();
	}

	/**
	 * Searches the concepts of attribute name and attribute value.
	 *
	 * @param queryParams
	 * @return List of {@link Relationship} matching the given Concept ID.
	 * @throws IOException
	 * @throws ParseException
	 * @throws org.apache.lucene.queryparser.classic.ParseException
	 */
	public List<Relationship> getConcepts(HashMap<String, List<String>> queryParams)
			throws IOException, java.text.ParseException, ParseException {
		Logger logger = LogManager.getLogger(LookupIndex.class);
		PropertyReader.loadSystemProperties();
		String relationshipType = "";
		if (LuceneUtility.relationTypeMap.containsValue(queryParams.get(TYPE + CONCEPTID).get(0))) {
			for (String key : LuceneUtility.relationTypeMap.keySet()) {
				if (queryParams.get(TYPE + CONCEPTID).get(0).equals(LuceneUtility.relationTypeMap.get(key))) {
					relationshipType = key;
				}
			}
		}

		String inputQuery = relationshipType;
		QueryParser queryParser = new QueryParser(TYPE + CONCEPTID, LuceneUtility.getAnalyzer());
		StringBuilder queryCriteria = new StringBuilder();
		if (queryParams.containsKey(SEMANTIC_TAG)) {
			List<String> semantictagList = queryParams.get(SEMANTIC_TAG);

			if (null == semantictagList || semantictagList.isEmpty()) {
				String strMessage = LuceneUtility.INVALID_PARAMETER + NEW_LINE + CLASS_NAME + this.getClass().getName() + NEW_LINE
						+ SEMANTIC_TAG + ":" + semantictagList;
				logger.error(LoggerUtility.Exception, strMessage);
				return Collections.emptyList();
			}

			// make all elements to lowercase
			for (int i = 0; i < semantictagList.size(); i++)
				semantictagList.set(i, semantictagList.get(i).toLowerCase());

			if (!semantictagList.contains(EnumSemanticTag.ALL.getValue())) {
				String semantictag = "";
				queryCriteria.append(" " + "(");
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

		if (queryParams.containsKey(DESTINATION + CONCEPTID)) {
			queryCriteria.append(" AND (" + DESTINATION + CONCEPTID + ":" +
				queryParams.get(DESTINATION + CONCEPTID).get(0) + ")");
		}
		queryParser.setDefaultOperator(org.apache.lucene.queryparser.classic.QueryParser.Operator.AND);
		queryParser.setAllowLeadingWildcard(true);
		return getRelationships(
				LuceneUtility.searchAgent.search(queryParser.parse(inputQuery + queryCriteria.toString()), RELATIONSHIP_ALL_RECORDS, RELATION_INDEX),
				ATTRIBUTE_TYPE);
	}

	public Set<String> getSemanticTags() throws ParseException, IOException {
		PropertyReader.loadSystemProperties();
		Set<String> semanticTags = new HashSet<>();
		IndexSearcher indexSearcher = null;
		String dataDir = PropertyReader.getProperty(DATA_DIR);
		if (dataDir != null && !dataDir.isEmpty()) {
			dataDir = dataDir + File.separator + SEMINDEX;
			File sematicIndexDir = new File(dataDir);
			if (!sematicIndexDir.exists())
				throw new IOException("Semantic index directory is not present");
			else if (!sematicIndexDir.isDirectory())
				throw new IOException("Semantic index is not a directory");
		}

		final String inputQuery = SEMANTIC_TAG + ":" + SEMANTIC_TAG;
		QueryParser queryParser = new QueryParser(inputQuery, LuceneUtility.getAnalyzer());
		Document document = null;
		if (inputQuery != null) {
			Query query = null;
			ScoreDoc[] results = null;
			query = queryParser.parse(inputQuery.trim());
			results = LuceneUtility.searchAgent.search(query, SEMANTIC_ALL_RECORDS, SEMINDEX);
			indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(SEMINDEX));
			for (int i = 0; i < results.length; i++) {
				document = indexSearcher.doc(results[i].doc);
				semanticTags.add(document.get(HIERARCHY));
			}
		}

		return semanticTags;
	}

	public List<String> getRelationType() throws ParseException, IOException {
		List<String> relation = null;
		PropertyReader.loadSystemProperties();
		IndexSearcher indexSearcher = null;
		String dataDir = PropertyReader.getProperty(DATA_DIR);
		if (dataDir != null && !dataDir.isEmpty()) {
			dataDir = dataDir + File.separator + REL_TYPE_INDEX;
			File relIndexDir = new File(dataDir);
			if (!relIndexDir.exists())
				throw new IOException("RelationType index directory is not present");
			else if (!relIndexDir.isDirectory())
				throw new IOException("RelationType index is not a directory");
		}
		final String inputQuery = RELATION_TYPE_ALL + ":" + RELATION_TYPE_ALL;
		QueryParser queryParser = new QueryParser(inputQuery, LuceneUtility.getAnalyzer());
		Document document = null;
		if (inputQuery != null) {
			Query query = null;
			ScoreDoc[] results = null;
			query = queryParser.parse(inputQuery.trim());
			results = LuceneUtility.searchAgent.search(query, RELATION_TYPE_ALL_RECORDS, REL_TYPE_INDEX);
			relation = new ArrayList<>();
			indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(REL_TYPE_INDEX));
			for (int i = 0; i < results.length; i++) {
				document = indexSearcher.doc(results[i].doc);
				relation.add(document.get(RELATION_TYPE).toLowerCase());
				LuceneUtility.relationTypeMap.put(document.get(CONCEPTID), document.get(RELATION_TYPE).toLowerCase());
			}
		}
		return relation;
	}

}
