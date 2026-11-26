import { useEffect, useState } from "react";
import DuplicateGroup from "../components/DuplicateGroup";
import { getDuplicates } from "../services/duplicateApi";
import type { DuplicateGroup as DuplicateGroupType } from "../services/duplicateApi";

function Duplicates() {
	const [groups, setGroups] = useState<DuplicateGroupType[]>([]);

	const loadGroups = async () => {
		try {
			setGroups(await getDuplicates());
		} catch (error) {
			console.error(error);
		}
	};

	useEffect(() => {
		loadGroups();
	}, []);

	return (
		<div className="container mt-4">
			<h2>Duplicate Files</h2>
			{groups.length === 0 ? (
				<p className="text-muted">No duplicate files found.</p>
			) : (
				groups.map((group, index) => (
					<DuplicateGroup
						key={`${group.checksum}-${index}`}
						group={group}
						onChanged={loadGroups}
					/>
				))
			)}
		</div>
	);
}

export default Duplicates;
