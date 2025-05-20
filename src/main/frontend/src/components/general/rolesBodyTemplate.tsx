import { Badge } from '@/components';
import { UserxDTO } from '@/generated-skeleton-api';

export const rolesToPrettyName = {
	NET_USER: 'Net User',
	NET_ADMIN: 'Net Admin',
	SYSTEM_ADMIN: 'Sys Admin',
};

/**
 * Renders the roles of a user as tags (such beautiful).
 * @param rowData
 */
export const rolesBodyTemplate = (rowData: UserxDTO) => {
	if (!rowData.roles) return null;
	return (
		<div className="space-x-2">
			{[...rowData.roles].map((role) => {
				return (
					<Badge
						key={role}
						variant="default"
					>
						{rolesToPrettyName[role] ?? role}
					</Badge>
				);
			})}
		</div>
	);
};
