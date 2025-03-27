import { Badge } from '@/components';
import { UserxDTO } from '../generated-skeleton-api';

/**
 * Renders the roles of a user as tags (such beautiful).
 * @param rowData
 */
export const rolesBodyTemplate = (rowData: UserxDTO) => {
	if (!rowData.roles) return null;
	return (
		<>
			{[...rowData.roles].map((role) => {
				return (
					<Badge
						key={role}
						variant="default"
					>
						{role}
					</Badge>
				);
			})}
		</>
	);
};
