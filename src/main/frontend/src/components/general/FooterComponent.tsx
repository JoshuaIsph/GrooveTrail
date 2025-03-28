import { rolesBodyTemplate } from '@/components';
import { useUser } from '@/Contexts';
import React from 'react';

export const FooterComponent: React.FC = () => {
	// get user context
	const { getCurrentUser } = useUser();

	// get current user
	const currentUser = getCurrentUser();

	return (
		<footer>
			<span>
				Logged in as: {currentUser?.firstName} {currentUser?.lastName} ({currentUser?.username})
			</span>
			<span>Roles:&ensp; {rolesBodyTemplate(currentUser)}</span>
		</footer>
	);
};
