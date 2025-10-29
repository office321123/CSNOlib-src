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
import java.util.Collections;
import java.util.Set;

import in.cdac.medinfo.csnotk.csnolib.luceneindexutils.RefsetExtensionIndex;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.Refset;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;


/**
 * Provides the basic methods to query the SNOMED CT repository for finding
 * {@link Concept}s related to Refsets and Extensions.
 */
public class RefsetExtensionService implements Serializable{
	private static final long serialVersionUID = 1L;
	private RefsetExtensionIndex refsetAgent = new RefsetExtensionIndex();


	/**
	 * Returns a {@link Set} of all Descendants {@link Refset}s for given concept identifier.	 *
	 * @return Set of {@link Refset}s.
	 */

	public Set<Refset> getAllRefset(){
		Logger logger = LogManager.getLogger(RefsetExtensionService.class);
		try{
			return refsetAgent.getAllRefset();
		}catch (ParseException | IOException | org.apache.lucene.queryparser.classic.ParseException e){
			//Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return Collections.emptySet();
	}

	/**
	 * Returns a {@link Set} of all Extensions {@link Refset}s.	 *
	 * @return Set of {@link Refset}s.
	 */

	public Set<Refset> getAllExtension(){
		Logger logger = LogManager.getLogger(RefsetExtensionService.class);
		try{
			return refsetAgent.getAllExtension();
		}catch (ParseException | IOException | org.apache.lucene.queryparser.classic.ParseException e){
			//Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return Collections.emptySet();
	}

	/**
	 * Returns a {@link Set} of all Refset Members {@link Concept}s for given concept refset identifier.
	 * @param id SNOMED CT concept identifier.
	 * @return Set of {@link Concept}s.
	 */
	public Set<Concept> getRefsetMember(String refsetId){
		Logger logger = LogManager.getLogger(RefsetExtensionService.class);
		try {
			return refsetAgent.getRefsetMember(refsetId);
		} catch (org.apache.lucene.queryparser.classic.ParseException | IOException | ParseException e) {
			logger.error(LoggerUtility.Exception, "{}{}",LoggerUtility.createErrorMessage(e),e.getMessage());
		}
		return Collections.emptySet();
	}

	/**
	 * Returns a {@link Set} of all Extension Members {@link Concept}s for given concept extension identifier.
	 * @param id SNOMED CT concept identifier.
	 * @param pageNumber records to load for a specific page (pagination).
	 * @return Set of {@link Concept}s.
	 */
	public Set<Concept> getExtensionMember(String moduleId, int pageNumber){
		Logger logger = LogManager.getLogger(RefsetExtensionService.class);
		try {
			return refsetAgent.getExtensionMember(moduleId, pageNumber);
		} catch (org.apache.lucene.queryparser.classic.ParseException | IOException | ParseException e) {
			logger.error(LoggerUtility.Exception, "{}{}",LoggerUtility.createErrorMessage(e),e.getMessage());
		}
		return Collections.emptySet();
	}



}


