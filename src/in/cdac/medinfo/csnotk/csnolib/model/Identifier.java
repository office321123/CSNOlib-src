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
package in.cdac.medinfo.csnotk.csnolib.model;

/**
 * Class inherited from {@link VersionedComponent} class.
 * Provides scope to associate alternate identifiers from other schemes
 * with any SNOMED CT Component. It is currently not in use.
 */
public class Identifier extends VersionedComponent
{
	/**
	 * Representation of the alternate identifier in the scheme.
	 */
	private String alternateIdentifier;
	/**
	 * Identifier of the concept from the metadata hierarchy that
	 * represents the scheme to which the identifier belongs .
	 */
	private long identifierSchemeId;
	/**
	 * SNOMED CT Concept Id to which the alternate identifier is
	 * associated.
	 */
	private long referencedComponentId;
	/**
	 * Returns the Id of the identifier scheme.
	 * @return identifierSchemeId
	 */
	public long getIdentifierSchemeId() {
		return identifierSchemeId;
	}
	/**
	 * sets the id of the identifier scheme.
	 * @param identifierSchemeId
	 *  						Id of identifier scheme.
	 */
	public void setIdentifierSchemeId(long identifierSchemeId) {
		this.identifierSchemeId = identifierSchemeId;
	}
	/**
	 * Returns id of the alternate identifier in other scheme.
	 * @return alternate Identifier.
	 */
	public String getAlternateIdentifier() {
		return alternateIdentifier;
	}
	/**
	 * Sets the alternate identifier value.
	 * @param alternateIdentifier
	 * 							Id of the alternate identifier in other scheme.
	 */
	public void setAlternateIdentifier(String alternateIdentifier) {
		this.alternateIdentifier = alternateIdentifier;
	}
	/**
	 * Returns the SNOMED CT Component id associated with the alternate
	 * identifier.
	 * @return referencedComponentId
	 * 								SNOMED CT Component id associated with the alternate
	 * 								identifier.
	 */
	public long getReferencedComponentId() {
		return referencedComponentId;
	}
	/**
	 * Sets the SNOMED CT Component id associated with the alternate
	 * identifier .
	 * @param referencedComponentId
	 * 								SNOMED CT Component id associated with the alternate
	 *								identifier.
	 */
	public void setReferencedComponentId(long referencedComponentId) {
		this.referencedComponentId = referencedComponentId;
	}

	@Override
	public String toString() {
		return "Identifier [alternateIdentifier=" + alternateIdentifier + ", identifierSchemeId="
				+ identifierSchemeId +", referencedComponentId="+referencedComponentId+ "]";
	}
	
}
