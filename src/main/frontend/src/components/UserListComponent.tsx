import React from 'react';

import { Button, Checkbox, DataTable } from '@/components/';
import { Column, ColumnDef, Row } from '@tanstack/react-table';
import { ArrowUpDown, LoaderCircle, SquareArrowOutUpRight, Trash2 } from 'lucide-react';
import { UserxDTO } from '../generated-skeleton-api';
import { rolesBodyTemplate } from './rolesBodyTemplate';

type TUserListProps = {
	users: UserxDTO[];
	loading: boolean;
	onEditUser: (user: UserxDTO) => void;
	onDeleteUser: (user: UserxDTO) => void;
};

/**
 * Component for displaying a list of users in a DataTable.
 * @param users the users to display
 * @param loading whether the users are loading
 * @param onEditUser callback when a user is edited
 * @param onDeleteUser callback when a user is deleted
 */
const UserListComponent: React.FC<TUserListProps> = ({ users, loading, onEditUser, onDeleteUser }) => {
	/**
	 * Renders the action buttons for a user.
	 * @param rowData
	 */
	const renderActionButtons = (row: Row<UserxDTO>) => {
		return (
			<div className="flex gap-2">
				<Button
					variant="outline"
					size="sm"
					onClick={() => onEditUser(row.original)}
				>
					<SquareArrowOutUpRight />
					Details
				</Button>
				<Button
					variant="destructive"
					size="sm"
					onClick={() => onDeleteUser(row.original)}
				>
					<Trash2 />
					Delete
				</Button>
			</div>
		);
	};

	/**
	 * Renders the column header with a sorting button.
	 * @param rowData
	 */
	const renderSortableColumnHeader = (header: string, column: Column<UserxDTO, unknown>) => {
		return (
			<Button
				variant="ghost"
				onClick={() => column.toggleSorting(column.getIsSorted() === 'asc')}
			>
				{header}
				<ArrowUpDown className="ml-2 h-4 w-4" />
			</Button>
		);
	};

	const columns: ColumnDef<UserxDTO>[] = [
		{
			accessorKey: 'username',
			header: ({ column }) => renderSortableColumnHeader('Username', column),
		},
		{
			accessorKey: 'firstName',
			header: ({ column }) => renderSortableColumnHeader('First Name', column),
		},
		{
			accessorKey: 'lastName',
			header: ({ column }) => renderSortableColumnHeader('Last Name', column),
		},
		{
			accessorKey: 'roles',
			header: 'Roles',
			cell: ({ row }) => rolesBodyTemplate(row.original),
		},
		{
			accessorKey: 'enabled',
			header: 'Enabled',
			cell: ({ row }) => (
				<Checkbox
					checked={row.original.enabled ?? false}
					disabled
				/>
			),
		},
		{
			id: 'actions',
			cell: ({ row }) => renderActionButtons(row),
		},
	];

	if (loading) {
		return (
			<div>
				<LoaderCircle />
			</div>
		);
	}

	return (
		<DataTable
			columns={columns}
			data={users}
		/>
	);
};

export default UserListComponent;
