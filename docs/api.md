# API endpoints

The main endpoints. The controllers in each backend feature folder have the full list.

## Authentication
- `POST /api/auth/register` - Register youth user
- `POST /api/auth/login` - Youth login
- `POST /api/admin/auth/sk-official/login` - SK Official login
- `POST /api/admin/auth/administrator/login` - Administrator login
- `POST /api/password-reset/forgot-password` - Request password reset
- `POST /api/password-reset/reset-password` - Reset password

## User Approval
- `GET /api/admin/users/pending` - Get pending users (SK Official/Admin)
- `POST /api/admin/users/{userId}/approve` - Approve user
- `POST /api/admin/users/{userId}/reject` - Reject user with reason

## Events
- `GET /api/sk/events` - Get all events
- `POST /api/sk/events` - Create event (SK Official/Admin)
- `PUT /api/sk/events/{id}` - Update event
- `DELETE /api/sk/events/{id}` - Delete event

## Concerns
- `GET /api/concerns/youth/{youthId}` - Get a youth's own concerns
- `GET /api/admin/concerns` - Get all concerns (SK Official/Admin)
- `POST /api/concerns` - Submit concern
- `PUT /api/concerns/{id}` - Edit an open concern
- `PATCH /api/admin/concerns/{id}/status` - Update concern status (SK Official/Admin)

## User Management
- `GET /api/administrator/users` - Get all users (Admin)
- `GET /api/administrator/youth-profiles` - Get youth profiles
- `GET /api/administrator/sk-officials` - Get SK officials
