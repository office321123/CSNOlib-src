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
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPTID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_FSN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DEFINITIONSTATUS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESCRIPTION_MODID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.EFFECTIVETIME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ISIMMEDIATECHILDREN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IS_PREFERRED_TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MODULEID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.PARENTID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.PREFERRED_NAME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SNOINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SOURCE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TCINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TYPEID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.COUNTOFCHILDREN;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.apache.lucene.document.Document;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;

import in.cdac.medinfo.csnotk.csnolib.commons.DBSchemaMapping;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumComponent;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDefStatus;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDescType;
import in.cdac.medinfo.csnotk.csnolib.model.ComponentFactory;
import in.cdac.medinfo.csnotk.csnolib.model.CompositeDescription;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.RelationshipTC;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;
//BooleanQuery for deletion
import org.apache.lucene.search.BooleanQuery;

/**
 * Implementation of document search functionality with Lucene version 8.7.0.
 * for explore API functionality is provided by this class.
 */
public class ExploreIndex implements Serializable{

	private static final long serialVersionUID = 1L;

	/**
	 * Searches for the top matching Descendents description.
	 *
	 * @param refsetId Identifier of Refset
	 * @return descriptions set of {@link Concept}s.
	 * @throws IOException              if any error occurs while processing.
	 * @throws java.text.ParseException
	 */
	private Set<Concept> getTopDescriptionsTC(ScoreDoc[] results, String refsetId)
			throws IOException, java.text.ParseException {
		Set<Concept> conceptSet = new HashSet<>();
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		IndexSearcher indexSearcher = null;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		Document document = null;
		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(refsetId));
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			Concept child = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
			child.setId(document.get(ID));
			child.setFullySpecifiedName(document.get(CONCEPT_FSN));
			child.setPreferredName(document.get(PREFERRED_NAME));
			child.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(DEFINITIONSTATUS)));
			child.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
			child.setModuleId(document.get(DESCRIPTION_MODID));
			child.setTime(simpleDateFormat.parse((document.get(EFFECTIVETIME))));
			conceptSet.add(child);
		}
		return conceptSet;
	}

	/**
	 * Searches given concept id in the SNOMED CT repository. returnLimit/MaxRecords
	 * - Maximum number of matching terms to be fetched.<br>
	 * <br>
	 * refsetId - Identifier of Refset from which search is to be done and null if
	 * search is to be done from whole SNOMED CT Terminology <br>
	 * <br>
	 *
	 * @return Set of {@link RelationshipTC} matching the given Concept ID.<br>
	 * @throws java.text.ParseException
	 */
	public Set<Concept> searchTC(String id) throws java.text.ParseException {
		Logger logger = LogManager.getLogger(ExploreIndex.class);
		Set<Concept> emptySet = Collections.emptySet();
		String inputQuery = "";
		inputQuery = id.trim();
		if (inputQuery.length() < 6) {
			return emptySet;
		}

		ScoreDoc[] results = null;
		QueryParser queryParser = null;
		queryParser = new QueryParser(PARENTID, LuceneUtility.getAnalyzer());
		queryParser.setDefaultOperator(QueryParser.Operator.AND);
		queryParser.setAllowLeadingWildcard(true);
		try {
			if (inputQuery != null) { // 3DEC2015
				Query query = null;
				query = queryParser.parse(inputQuery);
				results = LuceneUtility.searchAgent.search(query, 200000, TCINDEX);
				return getTopDescriptionsTC(results, TCINDEX);
			}
		} catch (ParseException |IOException e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return emptySet;
	}

	/**
	 * Searches for the immediate children descriptions.
	 *
	 * @param results  array of {@link ScoreDoc} elements.
	 * @param refsetId Identifier of Refset
	 * @return relationshipTC set of {@link RelationshipTC}.
	 * @throws IOException              if any error occurs while processing.
	 * @throws java.text.ParseException
	 **/
	private Set<RelationshipTC> getRelationshipTC(ScoreDoc[] results, String refsetId)
			throws IOException, java.text.ParseException {
		Set<RelationshipTC> relationshipTCList = new HashSet<>();
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		IndexSearcher indexSearcher = null;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		Document document = null;
		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(refsetId));
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			RelationshipTC relTc = new RelationshipTC();
			Concept child = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
			child.setId(document.get(ID));
			child.setFullySpecifiedName(document.get(CONCEPT_FSN));
			child.setPreferredName(document.get(PREFERRED_NAME));
			child.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(DEFINITIONSTATUS)));
			child.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
			child.setModuleId(document.get(DESCRIPTION_MODID));
			child.setTime(simpleDateFormat.parse((document.get(EFFECTIVETIME))));
			relTc.setChildConcept(child);
			relTc.setCountOfChildrens(Integer.parseInt(document.get(COUNTOFCHILDREN)));
			relTc.setIsImmediateChildren(Short.parseShort(document.get(ISIMMEDIATECHILDREN)));
			relationshipTCList.add(relTc);
		}
		return relationshipTCList;
	}

	/**
	 * Searches for the immediate children descriptions.
	 *
	 * @param conceptId Concept Id whose immediate children to search
	 * @return Set of {@link RelationshipTC} matching the given Concept ID.<br>
	 * @throws IOException              if any error occurs while processing.
	 * @throws java.text.ParseException
	 */
	public Set<RelationshipTC> getIsARelationshipsWithCount(String conceptId) {
		Logger logger = LogManager.getLogger(ExploreIndex.class);

		Set<RelationshipTC> emptySet = Collections.emptySet();
		String inputQueryS = "";
		inputQueryS = conceptId.trim();
		if (inputQueryS.length() < 6) {
			return emptySet;
		}
		ScoreDoc[] resultst = null;
		QueryParser queryParsers = null;
		queryParsers = new QueryParser(PARENTID, LuceneUtility.getAnalyzer());
		StringBuilder queryCriteria = new StringBuilder(
				PARENTID + ":" + inputQueryS + LuceneUtility.AND + ISIMMEDIATECHILDREN + ":1");
		queryParsers.setDefaultOperator(QueryParser.Operator.AND);
		queryParsers.setAllowLeadingWildcard(true);

		try {
			if (inputQueryS != null) { // 3DEC2015
				Query query = null;
				query = queryParsers.parse(queryCriteria.toString().trim());
				resultst = LuceneUtility.searchAgent.search(query, 200000, TCINDEX);

				try {
					return getRelationshipTC(resultst, TCINDEX);
				} catch (java.text.ParseException e) {
					// Log the Exception
					logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
				}
			}
		} catch (ParseException|IOException  e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return Collections.emptySet();

	}

    //ECL Methods

    //SEclAttribute

    /**
     * Searches for all {@link Concept}s
     * having the (attribute-value) relationship stated in query.
     *
     * @param builder {@link BooleanQuery} query object (based on the type of attribute - value relationship).
     * @return Set of {@link Concept}s.
     * @throws IOException
     * @throws java.text.ParseException
     * @throws ParseException
     */
    public Set<Concept> getConceptsFromQuery(BooleanQuery.Builder builder) throws IOException, java.text.ParseException  {
        ScoreDoc[] results = null;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
        results = LuceneUtility.searchAgent.search(builder.build(), 9000000, RELATION_INDEX);
        Set<Concept> finalSctIds = new HashSet<>();
        ComponentFactory componentFactory = ComponentFactory.getInstance();
        Document document = null;
        IndexSearcher indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(RELATION_INDEX));
        for (int i = 0; i < results.length; i++) {
            document = indexSearcher.doc(results[i].doc);
            Concept concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
            concept.setId(document.get(SOURCE + CONCEPTID));
            concept.setFullySpecifiedName(document.get(SOURCE + CONCEPT_FSN));
            concept.setPreferredName(document.get(SOURCE + PREFERRED_NAME));
            concept.setTime(simpleDateFormat.parse(document.get(SOURCE + EFFECTIVETIME)));
            concept.setActiveStatus(Byte.parseByte(document.get(SOURCE + ACTIVE)));
            concept.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(SOURCE + DEFINITIONSTATUS)));
            concept.setModuleId(document.get(SOURCE + MODULEID));
            finalSctIds.add(concept);
        }
        return finalSctIds;
    }

    //SSubExpressionConstraint

    /**
     * Searches given conceptId in the SNOMED CT repository
     * and returns {@link Concept} suited for ECL reponse.
     *
     * @param conceptId {@link String} search on the basis of given conceptId.
     * @return Object of {@link Concept} respected to given conceptId
     * @throws IOException
     * @throws java.text.ParseException
     * @throws ParseException
     */
    public Concept getConceptDetails(final String conceptId) throws IOException, java.text.ParseException, ParseException {
        if (conceptId == null)
            return null;
        Concept concept = (Concept) ComponentFactory.getInstance().getComponent(EnumComponent.CONCEPT, null);
        QueryParser queryParser = new QueryParser(CONCEPTID, LuceneUtility.getAnalyzer());
        StringBuilder queryCriteria = new StringBuilder(" " + CONCEPTID + ":" + conceptId);
        Query query = null;
        ScoreDoc[] results = null;
        query = queryParser.parse(queryCriteria.toString().trim());
        results = LuceneUtility.searchAgent.search(query, 100, null);
        Set<CompositeDescription> compositeDescription = LuceneUtility.searchAgent.getTopDescriptions(results, conceptId, null, true);
        for( CompositeDescription compositeDescriptionConcept : compositeDescription ) {
            if( compositeDescriptionConcept.getIsPreferredTerm().equals("1")
                && compositeDescriptionConcept.getLangCode().equalsIgnoreCase("en")
                && compositeDescriptionConcept.getType().equals(EnumDescType.SYNONYM.getValue()) ) {
                concept.setId(compositeDescriptionConcept.getConceptId());
                concept.setFullySpecifiedName(compositeDescriptionConcept.getConceptFsn());
                concept.setPreferredName(compositeDescriptionConcept.getTerm());
                concept.setTime(compositeDescriptionConcept.getTime());
                concept.setActiveStatus(compositeDescriptionConcept.getActiveStatus());
                concept.setDefinitionStatusId(EnumDefStatus.getEnum(compositeDescriptionConcept.getDefinitionStatus()));
                concept.setModuleId(compositeDescriptionConcept.getModuleId());
                break;
            }
        }
        return concept;
    }

    /**
     * Searches for all {@link Concept}s in SNOINDEX (wildcard query).
     *
     * @param builder {@link BooleanQuery} query object (all active concepts).
     * @return Set of {@link Concept}s.
     * @throws IOException
     * @throws java.text.ParseException
     * @throws ParseException
     */
    public Set<Concept> getAllConceptsForWildcard(BooleanQuery.Builder builder) throws IOException, java.text.ParseException, ParseException {
        Set<Concept> finalSctIds = new HashSet<>();
        ComponentFactory componentFactory = ComponentFactory.getInstance();
        ScoreDoc[] results = null;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
        results = LuceneUtility.searchAgent.search(builder.build(), 9000000, SNOINDEX);
        Document document = null;
        IndexSearcher indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(SNOINDEX));
        for (int i = 0; i < results.length; i++) {
            document = indexSearcher.doc(results[i].doc);
            Concept concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
            if( document.get(IS_PREFERRED_TERM).equals("1")
                && (document.get(DBSchemaMapping.DESCRIPTION_LANGUAGE_CODE)).equalsIgnoreCase("en")
                && document.get(TYPEID).equals(EnumDescType.SYNONYM.getValue()) ) {
                concept.setId(document.get(CONCEPTID));
                concept.setFullySpecifiedName(document.get(CONCEPT_FSN));
                concept.setPreferredName(document.get(TERM));
                concept.setTime(simpleDateFormat.parse(document.get(DBSchemaMapping.DESCRIPTION_EFFECTIVE_TIME)));
                concept.setActiveStatus(Byte.parseByte(document.get(ACTIVE)));
                concept.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(DEFINITIONSTATUS)));
                concept.setModuleId(document.get(DESCRIPTION_MODID));
                finalSctIds.add(concept);
            }
        }
        return finalSctIds;
    }

}
