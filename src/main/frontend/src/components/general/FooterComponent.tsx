import { rolesBodyTemplate } from '@/components';
import { useUser } from '@/Contexts';
import React from 'react';

export const FooterComponent: React.FC = () => {
	// get user context
	const { getCurrentUser } = useUser();

	// get current user
	const currentUser = getCurrentUser();

	return (
		<footer className="border-lightgrey fixed bottom-0 left-0 flex h-[45px] w-full items-center justify-between border-t bg-[#fff8f3] text-black">
			<span className="px-5">
				Logged in as: {currentUser?.firstName} {currentUser?.lastName} ({currentUser?.username})
			</span>
			<span className="flex flex-row items-center gap-2 px-5">Roles:&ensp; {rolesBodyTemplate(currentUser)}</span>
		</footer>
	);
};
