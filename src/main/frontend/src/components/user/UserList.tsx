import React from 'react';

import { useUser } from '@/Contexts';
import { UserxDTO } from '@/generated-skeleton-api';
import { LoaderCircle } from 'lucide-react';
import { UserLine } from './UserLine';

type TUserListProps = {
	users: UserxDTO[];
	loading: boolean;
	onEditUser?: (user: UserxDTO) => void;
	onDeleteUser: (user: UserxDTO) => void;
};

/**
 * Component for displaying a list of users in a DataTable.
 * @param users the users to display
 * @param loading whether the users are loading
 * @param onEditUser callback when a user is edited
 * @param onDeleteUser callback when a user is deleted
 */
export const UserList: React.FC<TUserListProps> = ({ users, loading, onEditUser, onDeleteUser }) => {
	const { getCurrentUser } = useUser();
	const currentUser = getCurrentUser();

	if (loading) {
		return (
			<div>
				<LoaderCircle />
			</div>
		);
	}

	if (!users || users.length == 0) {
		return <div className="mt-5 w-full text-center text-muted-foreground">No users yet.</div>;
	}

	return (
		<div className="overflow-hidden rounded-lg">
			{users.map((user) => (
				<UserLine
					isMe={currentUser.username === user.username}
					key={user.id}
					user={user}
					onEditUser={onEditUser}
					onDeleteUser={onDeleteUser}
				/>
			))}
		</div>
	);
};
