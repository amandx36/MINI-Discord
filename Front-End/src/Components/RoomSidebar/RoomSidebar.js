import React, { useState, useEffect } from 'react';
import { ROOMS_API } from '../../utils/constants';
import './RoomSidebar.css';

const RoomSidebar = ({ userName, onRoomSelect, activeRoomId, roomTokens }) => {
  const [rooms, setRooms] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [passwordInputs, setPasswordInputs] = useState({}); // { roomId: password }
  const [passwordErrors, setPasswordErrors] = useState({}); // { roomId: errorMessage }
  const [joiningRoom, setJoiningRoom] = useState(null); // roomId being joined

  // Load rooms on component mount
  useEffect(() => {
    loadRooms();
  }, []);

  const loadRooms = async () => {
    try {
      setLoading(true);
      setError(null);
      const response = await fetch(ROOMS_API);
      
      if (!response.ok) {
        throw new Error('Failed to load rooms');
      }
      
      const data = await response.json();
      setRooms(data);
    } catch (err) {
      console.error('Error loading rooms:', err);
      setError('Failed to load rooms');
    } finally {
      setLoading(false);
    }
  };

  const handleRoomClick = async (room) => {
    // If it's a PUBLIC room, join directly
    if (room.type === 'PUBLIC') {
      await joinRoom(room.id, null);
    } else {
      // For PROTECTED rooms, do nothing - password input will show
      // User needs to enter password first
    }
  };

  const joinRoom = async (roomId, password) => {
    try {
      setJoiningRoom(roomId);
      setPasswordErrors({ ...passwordErrors, [roomId]: null });

      const response = await fetch(`${ROOMS_API}/${roomId}/join`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          userName: userName,
          password: password,
        }),
      });

      if (response.status === 401) {
        // Wrong password
        setPasswordErrors({ ...passwordErrors, [roomId]: 'Wrong password' });
        return;
      }

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to join room');
      }

      const data = await response.json();
      
      // Clear password input after successful join
      setPasswordInputs({ ...passwordInputs, [roomId]: '' });
      setPasswordErrors({ ...passwordErrors, [roomId]: null });

      // Notify parent component with room info and token
      onRoomSelect(data.roomId, data.roomName, data.token);
      
    } catch (err) {
      console.error('Error joining room:', err);
      setPasswordErrors({ ...passwordErrors, [roomId]: err.message });
    } finally {
      setJoiningRoom(null);
    }
  };

  const handlePasswordSubmit = (roomId, e) => {
    e.preventDefault();
    const password = passwordInputs[roomId];
    if (password && password.trim()) {
      joinRoom(roomId, password.trim());
    }
  };

  const handlePasswordChange = (roomId, value) => {
    setPasswordInputs({ ...passwordInputs, [roomId]: value });
    // Clear error when user starts typing
    if (passwordErrors[roomId]) {
      setPasswordErrors({ ...passwordErrors, [roomId]: null });
    }
  };

  if (loading) {
    return (
      <div className="room-sidebar">
        <div className="room-sidebar-header">
          <h3>Rooms</h3>
        </div>
        <div className="room-sidebar-loading">Loading rooms...</div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="room-sidebar">
        <div className="room-sidebar-header">
          <h3>Rooms</h3>
        </div>
        <div className="room-sidebar-error">
          {error}
          <button onClick={loadRooms} className="room-retry-button">Retry</button>
        </div>
      </div>
    );
  }

  return (
    <div className="room-sidebar">
      <div className="room-sidebar-header">
        <h3>Rooms</h3>
      </div>
      
      <div className="room-list">
        {rooms.map((room) => {
          const isActive = activeRoomId === room.id;
          const isProtected = room.type === 'PROTECTED';
          const hasToken = roomTokens[room.id] !== undefined;
          const showPasswordInput = isProtected && !hasToken && !isActive;

          return (
            <div key={room.id} className="room-item-wrapper">
              <div 
                className={`room-item ${isActive ? 'room-item-active' : ''} ${isProtected && !hasToken ? 'room-item-locked' : ''}`}
                onClick={() => !showPasswordInput && handleRoomClick(room)}
                style={{ cursor: showPasswordInput ? 'default' : 'pointer' }}
              >
                <div className="room-item-info">
                  <span className="room-name"># {room.name}</span>
                  {isProtected && (
                    <span className="room-lock-icon" title="Protected Room">🔒</span>
                  )}
                </div>
              </div>

              {/* Password input for protected rooms */}
              {showPasswordInput && (
                <form 
                  className="room-password-form" 
                  onSubmit={(e) => handlePasswordSubmit(room.id, e)}
                >
                  <input
                    type="password"
                    className="room-password-input"
                    placeholder="Enter password"
                    value={passwordInputs[room.id] || ''}
                    onChange={(e) => handlePasswordChange(room.id, e.target.value)}
                    disabled={joiningRoom === room.id}
                  />
                  <button 
                    type="submit" 
                    className="room-password-button"
                    disabled={joiningRoom === room.id || !passwordInputs[room.id]}
                  >
                    {joiningRoom === room.id ? '...' : 'Join'}
                  </button>
                  
                  {passwordErrors[room.id] && (
                    <div className="room-password-error">
                      {passwordErrors[room.id]}
                    </div>
                  )}
                </form>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default RoomSidebar;
