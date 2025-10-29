/*******************************************************************************
 * Copyright 2016 Centre for Development of Advanced Computing(C-DAC), Pune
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
package in.cdac.medinfo.csnotk.csnolib.icdmap;

import java.util.List;

/**
 * Provides the mapping result.
 * It details the mapping status with list of mapping group.
 * 
 * @see MapGroup
 * @see MapAdvice
 */
public class MapResult {
	
	private Long conceptId;
	private String mapStatus;
	List<MapGroup> mapGroup;
	
	/**
	 * Gets the concept id.
	 * @return
	 * SNOMED CT (conceptId)
	 */
	public Long getConceptId() {
		return conceptId;
	}
	
	/**
	 * Sets the concept id.
	 * @param conceptId
	 * SNOMED CT (conceptId)
	 */
	public void setConceptId(Long conceptId) {
		this.conceptId = conceptId;
	}
	
	/**
	 * Gets the mapping status.
	 * NO_MAP_FOUND, MAP_FOUND, INDETERMINATE_MAP.
	 * @return
	 * map status
	 */
	public String getMapStatus() {
		return mapStatus;
	}
	
	/**
	 * Sets the mapping status.
	 * NO_MAP_FOUND, MAP_FOUND, INDETERMINATE_MAP.
	 * @param mapStatus
	 * map status
	 */
	public void setMapStatus(String mapStatus) {
		this.mapStatus = mapStatus;
	}
	
	/**
	 * Gets the list of map group.
	 * @return
	 * list of map group.
	 */
	public List<MapGroup> getMapGroup() {
		return mapGroup;
	}
	
	/**
	 * Sets the list of map group.
	 * @param mapGroup
	 * list of map group.
	 */
	public void setMapGroup(List<MapGroup> mapGroup) {
		this.mapGroup = mapGroup;
	}

}
