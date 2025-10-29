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

import org.apache.lucene.queryparser.classic.ParseException;

import in.cdac.medinfo.csnotk.csnolib.model.Identifier;
import in.cdac.medinfo.csnotk.csnolib.service.ImportService;
import in.cdac.medinfo.csnotk.csnolib.service.SearchService;

//Log4j
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;

/**
 * Sample class for LOINC code to SNOMED SCT ID (and vice versa) API.
 */
public class LOINCsnomedAPI {

	/**
	 * Main method
	 *
	 * @param args
	 * @throws ParseException
	 * @throws IOException
	 */
	public static void main(String[] args) throws IOException {
		ImportService importService= new ImportService();
		SearchService searchService = new SearchService();
		importService.init();
		Logger logger = LogManager.getLogger(SNOMEDAgentSearchAPI.class);
		//Creating Index
		logger.info(LoggerUtility.CONSOLE, "Do you want to create SNOMED CT database (y/n)");
		BufferedReader serviceInput = new BufferedReader(new InputStreamReader(System.in));
		try {
			String dbOverride = serviceInput.readLine();
			if (dbOverride.equalsIgnoreCase("y")) {
				logger.info(LoggerUtility.CONSOLE, "Please Enter SNOMED CT Release directory path till Snapshot");
				String snomedDirPath = serviceInput.readLine();
				boolean check = importService.createSNOMEDdb(snomedDirPath, true);
				if (check) {
					logger.info(LoggerUtility.CONSOLE, "Do you want to create SNOMED CT Refset database (y/n)");
					String refsetDbOverride = serviceInput.readLine();
					if (refsetDbOverride.equalsIgnoreCase("y")) {
						importService.createSNOMEDRefsetdb(snomedDirPath, true);
					}
				}

			}
		} catch (IOException e1) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e1));
		}

		logger.info(LoggerUtility.CONSOLE, "Do you want to create SNOMED CT Extension database (y/n)");

		try {
			String dbOverride = serviceInput.readLine();
			if (dbOverride.equalsIgnoreCase("y")) {
				logger.info(LoggerUtility.CONSOLE, "Please Enter SNOMED CT Extension Release directory path till Snapshot");
				String snomedExtDirPath = serviceInput.readLine();
				importService.createExtensiondb(snomedExtDirPath, true);
			}
		} catch (IOException e1) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e1));
		}
		//Index Creation Ends

		//LOINC - SNOMED CT Test
		Identifier identifierObj1 = searchService.searchLOINC("521221010000107");
		logger.info(LoggerUtility.CONSOLE, identifierObj1);
		Identifier identifierObj2 = searchService.searchLOINC("11558-4");
		logger.info(LoggerUtility.CONSOLE, identifierObj2);


	}
}
