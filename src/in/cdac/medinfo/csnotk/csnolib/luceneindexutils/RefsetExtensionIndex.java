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
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_FSN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_STATE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DEFINITIONSTATUS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESCRIPTION_MODID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DISTINCT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.INDEX_OFFSET;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFSETCOUNT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFSETTERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPTID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SNOINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TYPEID;


import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.HashMap;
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
import in.cdac.medinfo.csnotk.csnolib.commons.EnumLangRefset;
import in.cdac.medinfo.csnotk.csnolib.model.ComponentFactory;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.Refset;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;

/**
 * Implementation of document search functionality with Lucene version 8.7.0.
 * for Refset and Extension API functionality is provided by this class.
 */
public class RefsetExtensionIndex implements Serializable{

	private static final long serialVersionUID = 1L;

	private static final int RESPONSE_SIZE_FOR_EXTENSION = 100;

    private static HashMap<String,HashMap<Integer,Integer>> extensionIdMap = new HashMap<>();

	/**
	 * Returns a {@link Set} of all Refset.
	 *
	 * @return Set of {@link Refset}s.
	 */
	public Set<Refset> getAllRefset() throws ParseException, IOException, java.text.ParseException {
		PropertyReader.loadSystemProperties();
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		final String inputQuery = "1";
		QueryParser queryParser = new QueryParser(DISTINCT, LuceneUtility.getAnalyzer());
		Query query = null;
		ScoreDoc[] results = null;
		Document document = null;
		IndexSearcher indexSearcher = null;
		Set<Refset> list = new HashSet<>();
		query = queryParser.parse(inputQuery);
		results = LuceneUtility.searchAgent.search(query, INDEX_OFFSET, REFINDEX);

		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(REFINDEX));
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			Refset ref = new Refset();
			if (!document.get("RefsetCount").equalsIgnoreCase("0")) {
				Concept concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
				concept.setId(document.get(DBSchemaMapping.REFSET_ID));
				concept.setFullySpecifiedName(document.get(REFSETTERM));
				concept.setActiveStatus((byte) 1);
				ref.setRefsetCount(document.get(REFSETCOUNT));
				ref.setRefsetConcept(concept);
				list.add(ref);
			}
		}

		return list;
	}

	/**
	 * Returns a {@link Set} of all Extension.
	 *
	 * @return Set of {@link Refset}s.
	 */
	public Set<Refset> getAllExtension() throws ParseException, IOException, java.text.ParseException {
		PropertyReader.loadSystemProperties();
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		final String inputQuery = "2";
		QueryParser queryParser = new QueryParser(DISTINCT, LuceneUtility.getAnalyzer());
		Query query = null;
		ScoreDoc[] results = null;
		Document document = null;
		IndexSearcher indexSearcher = null;
		Set<Refset> list = new HashSet<>();
		query = queryParser.parse(inputQuery);
		results = LuceneUtility.searchAgent.search(query, INDEX_OFFSET, REFINDEX);

		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(REFINDEX));
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			Refset ref = new Refset();
			if (!document.get("ExtensionCount").equalsIgnoreCase("0")) {
				Concept concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
				concept.setId(document.get(DBSchemaMapping.DESCRIPTION_CONCEPT_ID));
				concept.setFullySpecifiedName(document.get("ExtensionFSN"));
				concept.setActiveStatus((byte) 1);
				ref.setRefsetCount(document.get("ExtensionCount"));
				ref.setRefsetConcept(concept);
				list.add(ref);
			}
		}

		return list;
	}

	/**
	 * Returns a {@link Set} of all Descendants {@link Concept}s for given concept
	 * identifier.
	 *
	 * @param id SNOMED CT concept identifier.
	 * @return Set of {@link Concept}s.
	 */
	public Set<Concept> getRefsetMember(String refsetId) throws ParseException, IOException, java.text.ParseException {
		if (refsetId == null)
			return Collections.emptySet();
		PropertyReader.loadSystemProperties();
		final String inputQuery = refsetId;
		QueryParser queryParser = new QueryParser(DBSchemaMapping.REFSET_ID, LuceneUtility.getAnalyzer());

		Query query = null;
		ScoreDoc[] results = null;
		query = queryParser.parse(inputQuery);
		results = LuceneUtility.searchAgent.search(query, INDEX_OFFSET, REFINDEX);
		return getRefSetConcept(results, REFINDEX, refsetId);
	}

	/**
	 * Returns a {@link Set} of all Descendants {@link Concept}s for given concept
	 * identifier. Used for Extension Member records.
	 * @param id SNOMED CT concept identifier.
     * @param pageNumber records to load for a specific page (pagination).
	 * @return Set of {@link Concept}s.
	 */
	public Set<Concept> getExtensionMember(String moduleId, int pageNumber) throws ParseException, IOException, java.text.ParseException {
		if (moduleId == null)
			return Collections.emptySet();
		PropertyReader.loadSystemProperties();
		final String inputQuery = moduleId;
		QueryParser queryParser = new QueryParser(DESCRIPTION_MODID, LuceneUtility.getAnalyzer());

		Query query = null;
		ScoreDoc[] results = null;
		query = queryParser.parse(inputQuery);
		results = LuceneUtility.searchAgent.search(query, 1000000, SNOINDEX);
		return getExtensionConcept(results, SNOINDEX, moduleId, pageNumber);
	}

	/**
	 * Searches for the concepts.
	 *
	 * @param results  array of {@link ScoreDoc} elements.
	 * @param refsetId Index Name
	 * @param refConceptId Identifier of Refset
	 * @return concepts set of {@link Concept}s.
	 * @throws IOException              if any error occurs while processing.
	 * @throws java.text.ParseException
	 */
	private Set<Concept> getRefSetConcept(ScoreDoc[] results, String refsetId, String refConceptId)
			throws IOException {

		Set<Concept> topDescriptions = new HashSet<>();
		IndexSearcher indexSearcher = null;
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(refsetId));
		processScoreDoc(results, refConceptId, topDescriptions, indexSearcher, componentFactory);
		return topDescriptions;
	}

	/**
	 * Searches for the concepts.
     * For Extension Member records
	 *
	 * @param results  array of {@link ScoreDoc} elements.
	 * @param refsetId Index Name
	 * @param refConceptId Identifier of Refset
     * @param pageNumber records to load for a specific page (pagination).
	 * @return concepts set of {@link Concept}s.
	 * @throws IOException              if any error occurs while processing.
	 * @throws java.text.ParseException
	 */
	private Set<Concept> getExtensionConcept(ScoreDoc[] results, String refsetId, String refConceptId, int pageNumber)
			throws IOException {
		Set<Concept> topDescriptions = new HashSet<>();
		IndexSearcher indexSearcher = null;
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		indexSearcher = LuceneUtility.getIndexSearcher(LuceneUtility.getIndexReader(refsetId));
		processScoreDocForExtension(results, refConceptId, topDescriptions, indexSearcher, componentFactory, pageNumber);
		return topDescriptions;
	}

	private void processScoreDoc(ScoreDoc[] results, String refConceptId, Set<Concept> topDescriptions,
		IndexSearcher indexSearcher, ComponentFactory componentFactory) throws IOException {
		Document document;
		for (int i = 0; i < results.length; i++) {
			document = indexSearcher.doc(results[i].doc);
			String temp = document.get("Distinct");
			if (temp == null) {
				if (EnumLangRefset.isValidEnum(refConceptId)) {
					addTopDescription(refConceptId, topDescriptions, componentFactory, document);
				} else {
					addTopDescription(topDescriptions, componentFactory, document);
				}

			}
		}
	}

    /**
     * Calculates startPoint, totalNumberOfRecordsInSet and nearestValue.
     * Helper function for processScoreDocForExtension.
     *
     * @param pageMap   contains page number as key and starting index as value for an extension
     * @param pageNumber   current page number
     * @param totalPages   total pages for an extension
     * @param extraRecords   no. of records in last page
     * @param ascOrDescSection   boolean value indicating location of current page (first or second half)
     * @return returnArray
     *                  contains startPoint at index 0,
     *                  nearestValue at index 1,
     *                  totalNumberOfRecordsInSet at index 2
     */
    private int[] getRequiredValuesForProcessing( HashMap<Integer, Integer> pageMap, int pageNumber,
           int totalPages, int extraRecords, boolean ascOrDescSection ) {
        int[] returnArray = new int[3];
        int startPoint = -1;
        int totalNumberOfRecordsInSet = -1;
        //-1 signifies page found
        int nearestValue = -1;
        //Page found
        if(pageMap.containsKey(pageNumber)) {
            startPoint = pageMap.get(pageNumber);
            if( pageNumber == totalPages )
                totalNumberOfRecordsInSet = extraRecords;
            else
                totalNumberOfRecordsInSet = RESPONSE_SIZE_FOR_EXTENSION;
        }
        //Not found
        else {
            //Find nearest in...
            nearestValue = pageNumber;
            //Ascending Section
            if( ascOrDescSection ) {
                do{
                    nearestValue--;
                    if(pageMap.containsKey(nearestValue)) {
                        startPoint = pageMap.get(nearestValue);
                        break;
                    }
                }while( nearestValue > 0 );
            }
            //Descending Section
            else {
                do{
                    nearestValue++;
                    if(pageMap.containsKey(nearestValue)) {
                        startPoint = pageMap.get(nearestValue);
                        break;
                    }
                }while( nearestValue < totalPages );
            }
            //If nearest found or starting from first
            if( nearestValue != totalPages) {
                //For Ascending Section
                if( ascOrDescSection ) {
                    totalNumberOfRecordsInSet = (pageNumber - nearestValue + 1 ) * RESPONSE_SIZE_FOR_EXTENSION;
                }
                //For Descending Section
                else {
                    totalNumberOfRecordsInSet = (nearestValue - pageNumber + 1 ) * RESPONSE_SIZE_FOR_EXTENSION;
                }
            }
            //nearest not found
            else {
                totalNumberOfRecordsInSet = extraRecords + (totalPages - pageNumber) * RESPONSE_SIZE_FOR_EXTENSION;
            }
        }
        //Setting values
        returnArray[0] = startPoint;
        returnArray[1] = nearestValue;
        returnArray[2] = totalNumberOfRecordsInSet;
        return returnArray;
    }

    /**
     * Returns count of members of an Extension from the Index.
     *
     * @param refConceptId
     *                  Module Identifier .
     * @return extensionCount
     *                  the total number of rows stored in index.
     */
    public long getExtensionCountFromIndex(String refConceptId) {
        Logger logger = LogManager.getLogger(RefsetExtensionIndex.class);
        long extensionCount=0;
        try {
            Set<Refset> refsetList = getAllExtension();
            for (Refset r : refsetList) {
                String refsetId = r.getRefsetConcept().getId();
                if (refsetId.equalsIgnoreCase(refConceptId)) {
                    extensionCount = Long.parseLong(r.getRefsetCount());
                    break;
                }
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
        return extensionCount;
    }

    //For Extension Member records
    private void processScoreDocForExtension(ScoreDoc[] results, String refConceptId, Set<Concept> topDescriptions,
        IndexSearcher indexSearcher, ComponentFactory componentFactory, int pageNumber) throws IOException {
        Logger logger = LogManager.getLogger(RefsetExtensionIndex.class);
        //Page Check 1
        if( pageNumber <= 0 ) {
            logger.error(LoggerUtility.ConsoleWithException, "Page {} is less than or equal to 0", pageNumber);
            return;
        }
        Document document;
        HashMap<Integer,Integer> pageMap = null;
        //Step 1:
        //Compute page number related variables
        long extensionCount = 0;
        extensionCount = getExtensionCountFromIndex( refConceptId );
        if( extensionCount == 0 )
            return;
        //Calculate total no. of pages
        int totalPages = (int) extensionCount / RESPONSE_SIZE_FOR_EXTENSION;
        int extraRecords = (int) extensionCount % RESPONSE_SIZE_FOR_EXTENSION;
        if( extraRecords > 0 )
            totalPages += 1;
        //Page Check 2
        if( pageNumber > totalPages ) {
            logger.error(LoggerUtility.ConsoleWithException, "Page {} is greater than the total pages in extension", pageNumber);
            return;
        }
        //Find out if page lies in
        //ascending or descending section.
        //true -> Ascending
        //false -> Descending
        boolean ascOrDescSection;
        if( pageNumber <= (totalPages / 2 ))
            ascOrDescSection = true;
        else
            ascOrDescSection = false;
        //Step 2:
        //Map of Modules (id)
        //if conceptId doesn't have a value
        if(!extensionIdMap.containsKey(refConceptId)) {
            pageMap = new HashMap<>();
            //first page starts from 0
            pageMap.put(1,0);
            //For last page
            //Since array starts from 0 to n - 1
            pageMap.put(totalPages, results.length - 1);
        }
        //if conceptId has a value
        else {
            pageMap = extensionIdMap.get(refConceptId);
        }
        //Step 3:
        //Calculate useful variables
        //Find if pageFound
        boolean pageFound = false;
        if(pageMap.containsKey(pageNumber)) {
            pageFound = true;
        }
        //Collect values from helper function
        int[] returnedValues = getRequiredValuesForProcessing(pageMap, pageNumber, totalPages, extraRecords, ascOrDescSection);
        int startPoint = returnedValues[0];
        int nearestValue = returnedValues[1];
        int totalNumberOfRecordsInSet = returnedValues[2];
        //Step 4:
        //Generating response
        //filling map with start points for different page numbers
        //(amongst other things)
        int i = startPoint;
        //Helper for child pages (nearestValue)
        //So that duplicate values don't set condition true
        //resulting in uneven no. of child pages
        boolean hasSizeChanged = true;
        int setSizeHolder = -1;
        //For descending section
        //different way to traverse based on starting point
        boolean startFromLast = false;
        if( nearestValue == totalPages )
            startFromLast = true;
        //Starting traversal and operations
        for (i = startPoint ; (ascOrDescSection) ?
                (i < results.length && topDescriptions.size() < totalNumberOfRecordsInSet) :
                (i >= 0 && topDescriptions.size() < totalNumberOfRecordsInSet) ;
                i = (ascOrDescSection) ? (++i) : (--i)) {
            if( topDescriptions.size() != setSizeHolder )
                hasSizeChanged = true;
            document = indexSearcher.doc(results[i].doc);
            String temp = document.get("Distinct");
            //For Ascending Section
            boolean conditionForActualResponse = (totalNumberOfRecordsInSet - topDescriptions.size()) == RESPONSE_SIZE_FOR_EXTENSION ;
            boolean conditionForChildPages =  (topDescriptions.size() >= RESPONSE_SIZE_FOR_EXTENSION)
                && ((topDescriptions.size() % RESPONSE_SIZE_FOR_EXTENSION) == 0) && hasSizeChanged;
            //For Descending Section
            boolean conditionForLastPage = (extraRecords != 0) && (nearestValue == totalPages) && (topDescriptions.size() == extraRecords);
            boolean conditionForChildPagesDesc = (topDescriptions.size() >= RESPONSE_SIZE_FOR_EXTENSION)
                    && (((topDescriptions.size() - extraRecords) % RESPONSE_SIZE_FOR_EXTENSION) == 0) && hasSizeChanged;
            //If page not found do...
            if( !pageFound ) {
                //Reset before final values
                if(conditionForActualResponse) {
                    pageMap.put(pageNumber, i);
                    totalNumberOfRecordsInSet = RESPONSE_SIZE_FOR_EXTENSION;
                    topDescriptions.clear();
                    pageFound = true;
                }
                //Indexing children
                else if( (ascOrDescSection) ? conditionForChildPages :
                       (startFromLast) ? (conditionForLastPage || conditionForChildPagesDesc) : conditionForChildPages) {
                    hasSizeChanged = false;
                    setSizeHolder = topDescriptions.size();
                    //Save i
                    if( ascOrDescSection )
                        pageMap.put(++nearestValue, i);
                    else
                        pageMap.put(--nearestValue, i);
                }
            }
            if (temp == null) {
                addTopDescriptionForExtension(topDescriptions, componentFactory, document);
            }
        }
        //Mapping page number to i
        if( (ascOrDescSection) ?
                (pageNumber != (totalPages / 2)) : ((pageNumber - 1) != (totalPages / 2 )) ) {
            if( ascOrDescSection )
                pageMap.put(pageNumber + 1, i);
            else
                pageMap.put(pageNumber - 1, i);
        }
        //Storing pageMap for an extension
        extensionIdMap.put(refConceptId, pageMap);
    }

	private void addTopDescription(Set<Concept> topDescriptions, ComponentFactory componentFactory, Document document) {
		Logger logger = LogManager.getLogger(RefsetExtensionIndex.class);
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
		if ((document.get(DBSchemaMapping.REFSET_ACTIVE)).equalsIgnoreCase("1")) {
			Concept concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
			concept.setId(document.get(CONCEPTID));
			concept.setActiveStatus(Byte.parseByte(document.get(CONCEPT_STATE)));
			concept.setModuleId(document.get(DBSchemaMapping.REFSET_MODULE_ID));
			concept.setFullySpecifiedName(document.get(CONCEPT_FSN));
			//Added more properties for ECL
			//Removing extra space added during index creation
			concept.setPreferredName(document.get(TERM).replace("( ", "("));
			concept.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(DEFINITIONSTATUS)));
			try {
			    concept.setTime(simpleDateFormat.parse(document.get(DBSchemaMapping.DESCRIPTION_EFFECTIVE_TIME)));
			} catch (java.text.ParseException e) {
			    concept.setTime(null);
			    logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
			topDescriptions.add(concept);
		}
	}

    private void addTopDescription(String refConceptId, Set<Concept> topDescriptions, ComponentFactory componentFactory,
            Document document) {
        Logger logger = LogManager.getLogger(RefsetExtensionIndex.class);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(LuceneUtility.E_MMM_DD_HH_MM_SS_Z_YYYY, Locale.ENGLISH);
        if ((document.get(DBSchemaMapping.DESCRIPTION_LANGUAGE_CODE)).equalsIgnoreCase(
                EnumLangRefset.getEnum(refConceptId).getId()) && refConceptId.contains("1000189")
                && document.get(TYPEID).equalsIgnoreCase(EnumDescType.SYNONYM.getValue())
                && (document.get(ACTIVE)).equalsIgnoreCase("1")) {
            Concept concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
            concept.setId(document.get(CONCEPTID));
            concept.setActiveStatus(Byte.parseByte(document.get(CONCEPT_STATE)));
            concept.setModuleId(document.get(DBSchemaMapping.REFSET_MODULE_ID));
            concept.setFullySpecifiedName(document.get(CONCEPT_FSN));
            //Added more properties for ECL
            //Removing extra space added during index creation
            concept.setPreferredName(document.get(TERM).replace("( ", "("));
            concept.setDefinitionStatusId(EnumDefStatus.getEnum(document.get(DEFINITIONSTATUS)));
            try {
                concept.setTime(simpleDateFormat.parse(document.get(DBSchemaMapping.DESCRIPTION_EFFECTIVE_TIME)));
            } catch (java.text.ParseException e) {
                concept.setTime(null);
                logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
            }
            topDescriptions.add(concept);

        }
    }

    //For Extension Member records
	private void addTopDescriptionForExtension(Set<Concept> topDescriptions, ComponentFactory componentFactory, Document document) {
        if ((document.get(ACTIVE)).equalsIgnoreCase("1")
				&& (document.get(DBSchemaMapping.REFSETLANG_REFSET_ID)).equalsIgnoreCase(EnumLangRefset.US.getId())
				&& (document.get(TYPEID)).equalsIgnoreCase(EnumDescType.FULLY_SPECIFIED_NAME.getValue()) ) {
            Concept concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, null);
            concept.setId(document.get(CONCEPTID));
            concept.setActiveStatus(Byte.parseByte(document.get(CONCEPT_STATE)));
            concept.setModuleId(document.get(DESCRIPTION_MODID));
            concept.setFullySpecifiedName(document.get(CONCEPT_FSN));
            topDescriptions.add(concept);
        }
	}

}
