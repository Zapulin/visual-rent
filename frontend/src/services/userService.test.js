import { userHttp } from './httpService';
import { getUserById, updateUser } from './userService';

jest.mock('./httpService', () => ({
    userHttp: {
        get: jest.fn(),
        put: jest.fn(),
    },
}));

describe('User service', () => {
    afterEach(() => {
        jest.clearAllMocks();
    });

    describe('getUserById', () => {
        it('should return user data when request is successful', async () => {
            const mockUserId = 1;
            const mockUserData = {
                id: 1,
                fullName: 'Test User',
                email: 'test@example.com',
                phoneNumber: '123456789'
            };
            const mockResponse = { data: mockUserData };
            userHttp.get.mockResolvedValue(mockResponse);

            const result = await getUserById(mockUserId);

            expect(userHttp.get).toHaveBeenCalledWith('/users/1', {
                withCredentials: true
            });
            expect(result).toEqual(mockUserData);
        });
    });

    describe('updateUser', () => {
        it('should update user data when request is successful', async () => {
            const mockUserId = 1;
            const mockUserData = {
                fullName: 'Updated User',
                email: 'updated@example.com',
                phoneNumber: '987654321'
            };
            const mockResponse = { data: {} };
            userHttp.put.mockResolvedValue(mockResponse);

            const result = await updateUser(mockUserId, mockUserData);

            expect(userHttp.put).toHaveBeenCalledWith('/users/1', mockUserData, {
                withCredentials: true
            });
            expect(result).toEqual({});
        });
    });
});
